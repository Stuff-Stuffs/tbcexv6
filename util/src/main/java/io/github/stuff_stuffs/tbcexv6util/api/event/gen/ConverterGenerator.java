package io.github.stuff_stuffs.tbcexv6util.api.event.gen;

import io.github.stuff_stuffs.tbcexv6util.api.asm.*;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;

final class ConverterGenerator {
    private static final String DEFAULT_VALUE_FACTORY_FIELD_NAME = "VALUE_FACTORY";

    static MethodHandle converter(final Class<?> mutClass, final Class<?> viewClass, final EventFactoryGenerator.Methods methods) {
        final List<ClassBuilder> builders = new ObjectArrayList<>();
        final Type thisType = Type.getType("Lio/github/stuff_stuffs/tbcexv4util/event/gen/GeneratedConverter;");
        final String fieldName = "viewDelegate";


        builders.add(
                ClassBuilder.sequence(
                        ClassBuilder.method(
                                AsmUtil.CONSTRUCTOR_NAME,
                                Type.VOID_TYPE,
                                List.of(
                                        Type.getType(viewClass)
                                ),
                                Opcodes.ACC_PUBLIC,
                                CodeBuilder.sequence(
                                        MethodCall.instanceThis(
                                                Object.class
                                        ).buildSuperInit(),
                                        CodeBuilder.fieldStore(
                                                fieldName,
                                                CodeBuilder.var(
                                                        AsmUtil.VarOperation.LOAD,
                                                        Variables.parameter(0)
                                                )
                                        )
                                )
                        )
                )
        );

        MethodCall viewMethodCall = MethodCall.instance(viewClass, CodeBuilder.thisField(AsmUtil.VarOperation.LOAD, fieldName));

        final Parameter[] mutParams = methods.mutMethod().getParameters();
        final Parameter[] viewParams = methods.viewMethod().getParameters();
        int viewIndex = 0;
        for (int mutIndex = 0; mutIndex < mutParams.length; mutIndex++) {
            final Parameter parameter = mutParams[mutIndex];
            if (parameter.isAnnotationPresent(EventDropArg.class)) {
                continue;
            }
            final Type viewParamType = Type.getType(viewParams[viewIndex].getType());
            viewMethodCall = viewMethodCall.add(viewParamType, CodeBuilder.sequence(
                    CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(mutIndex)),
                    CodeBuilder.checkCast(viewParamType)
            ));
            viewIndex++;
        }
        final Type mutRetType = Type.getType(methods.mutMethod().getReturnType());
        if (methods.defaultValueFactory() != null) {
            builders.add(
                    ClassBuilder.field(
                            DEFAULT_VALUE_FACTORY_FIELD_NAME,
                            AsmUtil.METHOD_HANDLE_TYPE,
                            Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL
                    )
            );
            builders.add(
                    ClassBuilder.method(
                            AsmUtil.STATIC_CONSTRUCTOR_NAME,
                            Type.VOID_TYPE,
                            List.of(),
                            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                            CodeBuilder.fieldStore(
                                    DEFAULT_VALUE_FACTORY_FIELD_NAME,
                                    AsmUtil.classData(
                                            MethodHandle.class
                                    )
                            )
                    )
            );
        }
        final CodeBuilder body;
        if (methods.defaultValueFactory() != null) {
            body = CodeBuilder.sequence(
                    viewMethodCall.build(methods.viewMethod().getName(), Type.VOID_TYPE, true),
                    EventFactoryGenerator.defaultValue(methods, DEFAULT_VALUE_FACTORY_FIELD_NAME),
                    CodeBuilder.ret(AsmUtil.OpKind.of(mutRetType))
            );
        } else {
            body = CodeBuilder.sequence(
                    viewMethodCall.build(methods.viewMethod().getName(), Type.VOID_TYPE, true),
                    CodeBuilder.ret(AsmUtil.OpKind.VOID)
            );
        }
        builders.add(
                ClassBuilder.method(
                        methods.mutMethod().getName(),
                        mutRetType,
                        Arrays.stream(methods.mutMethod().getParameterTypes()).map(Type::getType).toList(),
                        Opcodes.ACC_PUBLIC,
                        body
                )
        );
        final MethodHandles.Lookup lookup = MethodHandleUtil.defineHidden(ClassBuilder.build(builders, Opcodes.ACC_PUBLIC, thisType, AsmUtil.OBJECT_TYPE, List.of(Type.getType(mutClass)), null), MethodHandles.lookup(), methods.defaultValueFactory());
        return MethodHandleUtil.findConstructor(lookup, MethodType.methodType(void.class, viewClass));
    }
}
