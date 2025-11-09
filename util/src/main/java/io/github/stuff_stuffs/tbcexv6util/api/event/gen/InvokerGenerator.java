package io.github.stuff_stuffs.tbcexv6util.api.event.gen;

import io.github.stuff_stuffs.tbcexv6util.api.asm.*;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;

final class InvokerGenerator {
    private static final String DEFAULT_VALUE_FACTORY_FIELD_NAME = "VALUE_FACTORY";
    private static final String VALUE_COMBINER_FIELD_NAME = "VALUE_COMBINER";

    //expects an index into the arrField array to be on top of the stack
    private static MethodCall.Built invokerCall(final Class<?> mutClass, final Method method, final String arrField) {
        MethodCall methodCall = MethodCall.instance(mutClass, CodeBuilder.sequence(
                CodeBuilder.thisField(AsmUtil.VarOperation.LOAD, arrField),
                CodeBuilder.insn(Opcodes.AALOAD)
        ));
        final Parameter[] parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            final Parameter parameter = parameters[i];
            final Type castedType = Type.getType(EventFactoryGenerator.viewable(parameter));
            final CodeBuilder builder = CodeBuilder.sequence(
                    CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(i)),
                    CodeBuilder.checkCast(castedType)
            );
            methodCall = methodCall.add(castedType, builder);
        }

        return methodCall.build(method.getName(), Type.getType(method.getReturnType()), true);
    }


    static MethodHandle invoker(final Class<?> mutClass, final EventFactoryGenerator.Methods methods) {
        final List<ClassBuilder> builders = new ObjectArrayList<>();
        final Type thisType = Type.getType("Lio/github/stuff_stuffs/tbcexv4util/event/gen/GeneratedInvoker;");
        final String arrField = "listener";
        CodeBuilder staticInit = CodeBuilder.NOOP;

        builders.add(ClassBuilder.field(arrField, AsmUtil.asArray(mutClass), Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL));
        if(methods.defaultValueFactory()!=null) {
            builders.add(ClassBuilder.field(DEFAULT_VALUE_FACTORY_FIELD_NAME, AsmUtil.METHOD_HANDLE_TYPE, Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL));
            staticInit = CodeBuilder.sequence(staticInit, CodeBuilder.fieldStore(DEFAULT_VALUE_FACTORY_FIELD_NAME, CodeBuilder.sequence(
                    AsmUtil.classData(EventFactoryGenerator.Methods.class),
                    CodeBuilder.field(AsmUtil.VarOperation.LOAD, "defaultValueFactory")
            )));
        }
        if (methods.resultCombiner() != null) {
            builders.add(ClassBuilder.field(VALUE_COMBINER_FIELD_NAME, AsmUtil.METHOD_HANDLE_TYPE, Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL));
            staticInit = CodeBuilder.sequence(staticInit, CodeBuilder.fieldStore(VALUE_COMBINER_FIELD_NAME, CodeBuilder.sequence(
                    AsmUtil.classData(EventFactoryGenerator.Methods.class),
                    CodeBuilder.field(AsmUtil.VarOperation.LOAD, "resultCombiner")
            )));
        }
        builders.add(ClassBuilder.method(AsmUtil.STATIC_CONSTRUCTOR_NAME, Type.VOID_TYPE, List.of(), Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, staticInit));

        builders.add(ClassBuilder.method(AsmUtil.CONSTRUCTOR_NAME, Type.VOID_TYPE, List.of(AsmUtil.asArray(Object.class)), Opcodes.ACC_PUBLIC, CodeBuilder.sequence(
                MethodCall.instanceThis(
                        Object.class
                ).buildSuperInit(),
                CodeBuilder.fieldStore(arrField, CodeBuilder.allocateArray(
                                Type.getType(mutClass),
                                CodeBuilder.sequence(
                                        CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(0)),
                                        CodeBuilder.insn(Opcodes.ARRAYLENGTH)
                                )
                        )
                ),
                MethodCall.noArgStatic(System.class).add(
                        AsmUtil.OBJECT_TYPE,
                        CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(0))
                ).add(
                        Type.INT_TYPE,
                        CodeBuilder.ldc(0)
                ).add(
                        AsmUtil.OBJECT_TYPE,
                        CodeBuilder.thisField(AsmUtil.VarOperation.LOAD, arrField)
                ).add(
                        Type.INT_TYPE, CodeBuilder.ldc(0)
                ).add(
                        Type.INT_TYPE,
                        CodeBuilder.sequence(
                                CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(0)),
                                CodeBuilder.insn(Opcodes.ARRAYLENGTH)
                        )
                ).build(
                        "arrayCopy",
                        Type.VOID_TYPE,
                        false
                )
        )));
        final MethodCall.Built invokerCall = invokerCall(mutClass, methods.viewMethod(), arrField);

        final Method method = methods.mutMethod();
        final List<Type> argTypes = Arrays.stream(method.getParameterTypes()).map(Type::getType).toList();
        final CodeBuilder head;
        final CodeBuilder body;
        final CodeBuilder tail;
        if (method.getReturnType() == void.class) {
            head = CodeBuilder.NOOP;
            body = invokerCall;
            tail = CodeBuilder.ret(AsmUtil.OpKind.VOID);
        } else {
            final String value = "value";
            final Type type = Type.getType(methods.mutMethod().getReturnType());
            head = CodeBuilder.sequence(
                    CodeBuilder.allocateVar(value, type),
                    EventFactoryGenerator.defaultValue(methods, DEFAULT_VALUE_FACTORY_FIELD_NAME),
                    CodeBuilder.var(AsmUtil.VarOperation.STORE, value)
            );
            body = MethodCall
                    .instance(
                            AsmUtil.METHOD_HANDLE_TYPE,
                            CodeBuilder.thisField(
                                    AsmUtil.VarOperation.LOAD,
                                    VALUE_COMBINER_FIELD_NAME)
                    ).add(
                            type,
                            CodeBuilder.var(
                                    AsmUtil.VarOperation.LOAD,
                                    value
                            )
                    ).add(
                            type,
                            invokerCall
                    ).build(
                            "invoke",
                            type,
                            false
                    );
            tail = CodeBuilder.ret(AsmUtil.OpKind.of(type));
        }
        final String idx = "idx";
        final String len = "len";
        builders.add(ClassBuilder.method(method.getName(), Type.getType(method.getReturnType()), argTypes, Opcodes.ACC_PUBLIC, CodeBuilder.sequence(
                CodeBuilder.allocateLabel(beginLoop ->
                        CodeBuilder.allocateLabel(endLoop ->
                                CodeBuilder.sequence(
                                        head,
                                        CodeBuilder.allocateVar("len", Type.INT_TYPE),
                                        CodeBuilder.thisField(AsmUtil.VarOperation.LOAD, arrField),
                                        CodeBuilder.insn(Opcodes.ARRAYLENGTH),
                                        CodeBuilder.var(AsmUtil.VarOperation.STORE, len),
                                        CodeBuilder.allocateVar(idx, Type.INT_TYPE),
                                        CodeBuilder.insn(Opcodes.ICONST_0),
                                        CodeBuilder.var(AsmUtil.VarOperation.STORE, idx),
                                        CodeBuilder.label(beginLoop),
                                        CodeBuilder.var(AsmUtil.VarOperation.LOAD, idx),
                                        CodeBuilder.insn(Opcodes.DUP),
                                        CodeBuilder.var(AsmUtil.VarOperation.LOAD, len),
                                        CodeBuilder.jump(Opcodes.IF_ICMPNE, endLoop),
                                        body,
                                        CodeBuilder.var(AsmUtil.VarOperation.LOAD, idx),
                                        CodeBuilder.insn(Opcodes.IINC),
                                        CodeBuilder.var(AsmUtil.VarOperation.STORE, idx),
                                        CodeBuilder.jump(Opcodes.GOTO, beginLoop),
                                        CodeBuilder.label(endLoop),
                                        tail
                                )
                        )
                )
        )));

        final MethodHandles.Lookup lookup = MethodHandleUtil.defineHidden(ClassBuilder.build(builders, Opcodes.ACC_PUBLIC, thisType, AsmUtil.OBJECT_TYPE, List.of(Type.getType(mutClass)), null), MethodHandles.lookup(), methods);

        return MethodHandleUtil.findConstructor(lookup, MethodType.methodType(void.class, mutClass));
    }
}
