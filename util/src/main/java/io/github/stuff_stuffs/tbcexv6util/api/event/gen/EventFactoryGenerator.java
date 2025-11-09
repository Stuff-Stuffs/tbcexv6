package io.github.stuff_stuffs.tbcexv6util.api.event.gen;

import io.github.stuff_stuffs.tbcexv6util.api.asm.*;
import io.github.stuff_stuffs.tbcexv6util.api.event.EventKey;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.AccessFlag;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class EventFactoryGenerator {
    private EventFactoryGenerator() {
    }

    static Class<?> viewable(final Class<?> clazz) {
        Class<?> target = clazz;
        while (target != Object.class) {
            if (target.isAnnotationPresent(EventViewable.class)) {
                return target.getAnnotation(EventViewable.class).viewClass();
            }
            target = target.getSuperclass();
        }
        return clazz;
    }

    static Class<?> viewable(final Parameter parameter) {
        Class<?> clazz;
        if (parameter.isAnnotationPresent(EventViewable.class)) {
            clazz = parameter.getAnnotation(EventViewable.class).viewClass();
        } else {
            clazz = parameter.getType();
        }
        return viewable(clazz);
    }

    private static @Nullable MethodHandle findDefaultValueFactory(Class<?> returnType, Class<?>[] parameterTypes, Class<?> mutClass) {
        final MethodHandle defaultValueFactory;
        if (returnType == void.class) {
            return null;
        } else {
            final Method[] valueFactory = Arrays.stream(mutClass.getMethods()).filter(method -> method.accessFlags().contains(AccessFlag.STATIC) && method.isAnnotationPresent(EventDefaultValueFactory.class)).toArray(Method[]::new);
            if (valueFactory.length == 1) {
                if (valueFactory[0].getReturnType() != returnType || !Arrays.equals(valueFactory[0].getParameterTypes(), parameterTypes)) {
                    throw new RuntimeException();
                }
                try {
                    defaultValueFactory = MethodHandles.lookup().unreflect(valueFactory[0]);
                } catch (final IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            } else {
                final Field[] fields = Arrays.stream(mutClass.getFields()).filter(field -> field.accessFlags().contains(AccessFlag.STATIC) && field.accessFlags().contains(AccessFlag.PUBLIC) && field.isAnnotationPresent(EventDefaultValueFactory.class)).toArray(Field[]::new);
                if (fields.length != 1) {
                    throw new RuntimeException();
                }
                final Field f = fields[0];
                if (f.getType() == Supplier.class) {
                    try {
                        defaultValueFactory = MethodHandles.dropArguments(MethodHandles.lookup().findVirtual(Supplier.class, "get", MethodType.methodType(Object.class)).bindTo(f.get(null)).asType(MethodType.methodType(returnType)), 0, parameterTypes);
                    } catch (final NoSuchMethodException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    throw new RuntimeException();
                }
            }
        }

        return defaultValueFactory;
    }

    private static @Nullable MethodHandle findResultCombiner(Class<?> returnType, Class<?>[] parameterTypes, Class<?> mutClass) {
        final Method[] resultCombiner = Arrays.stream(mutClass.getMethods()).filter(method -> method.accessFlags().contains(AccessFlag.STATIC) && method.isAnnotationPresent(EventResultCombiner.class)).toArray(Method[]::new);
        if (resultCombiner.length == 1) {
            if (resultCombiner[0].getReturnType() != returnType || resultCombiner[0].getParameterCount() != 1 ||  !(resultCombiner[0].getParameterTypes()[0] == returnType && resultCombiner[0].getParameterTypes()[1] == returnType)) {
                throw new RuntimeException();
            }
            try {
                return MethodHandles.lookup().unreflect(resultCombiner[0]);
            } catch (final IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        final Field[] fields = Arrays.stream(mutClass.getFields()).filter(field -> field.accessFlags().contains(AccessFlag.STATIC) && field.accessFlags().contains(AccessFlag.PUBLIC) && field.isAnnotationPresent(EventResultCombiner.class)).toArray(Field[]::new);
        if (fields.length != 1) {
            throw new RuntimeException();
        }
        final Field f = fields[0];
        if (f.getType() == Supplier.class) {
            try {
                return MethodHandles.dropArguments(MethodHandles.lookup().findVirtual(BiFunction.class, "apply", MethodType.methodType(Object.class, Object.class, Object.class)).bindTo(f.get(null)).asType(MethodType.methodType(returnType, returnType, returnType)), 0, parameterTypes);
            } catch (final NoSuchMethodException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        } else {
            throw new RuntimeException();
        }
    }

    private static Methods findMethods(final Class<?> mutClass, final Class<?> viewClass) {
        if (!mutClass.isInterface() || !viewClass.isInterface()) {
            throw new RuntimeException();
        }
        final Predicate<Method> pred = method -> !method.isDefault() && method.getDeclaringClass() != Object.class && !method.accessFlags().contains(AccessFlag.STATIC);
        final Method[] mutMethod = Arrays.stream(mutClass.getMethods()).filter(pred).toArray(Method[]::new);
        final Method[] viewMethod = Arrays.stream(viewClass.getMethods()).filter(pred).toArray(Method[]::new);
        if (mutMethod.length != 1 || viewMethod.length != 1) {
            throw new RuntimeException();
        }
        if (viewMethod[0].getReturnType() != void.class) {
            throw new RuntimeException();
        }

        int index = 0;
        final Parameter[] parameters = mutMethod[0].getParameters();
        final Class<?>[] viewTypes = viewMethod[0].getParameterTypes();
        for (final Parameter parameter : parameters) {
            if (!parameter.isAnnotationPresent(EventDropArg.class)) {
                if (!viewTypes[index++].isAssignableFrom(viewable(parameter.getType()))) {
                    throw new RuntimeException();
                }
            }
        }

        return new Methods(mutMethod[0], viewMethod[0], findDefaultValueFactory(mutMethod[0].getReturnType(), mutMethod[0].getParameterTypes(), mutClass), findResultCombiner(mutMethod[0].getReturnType(), mutMethod[0].getParameterTypes(), mutClass));
    }

    static MethodCall.Built defaultValue(Methods methods, String field) {
        final MethodHandle factory = methods.defaultValueFactory;
        final Method mutCall = methods.mutMethod;
        MethodCall methodCall = MethodCall.instance(AsmUtil.METHOD_HANDLE_TYPE, CodeBuilder.thisField(AsmUtil.VarOperation.LOAD, field));
        if (factory.type().parameterCount() != 0) {
            Class<?>[] types = mutCall.getParameterTypes();
            for (int i = 0; i < types.length; i++) {
                methodCall = methodCall.add(Type.getType(types[i]), CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.parameter(i)));
            }
        }
        return methodCall.build("invoke", Type.getType(factory.type().returnType()), false, Opcodes.INVOKEVIRTUAL);
    }


    public static <Mut, View> EventKey.Factory<Mut, View> create(final Class<Mut> mutClass, final Class<View> viewClass) {
        final Methods methods = findMethods(mutClass, viewClass);
        final Type factoryType = Type.getType(EventKey.Factory.class);
        final List<ClassBuilder> builders = new ObjectArrayList<>();
        final Type thisType = Type.getType("Lio/github/stuff_stuffs/tbcexv4util/event/gen/GeneratedFactory;");

        final String converterFieldName = "converterConstructor";
        final String invokerFieldName = "invokerConstructor";
        builders.add(
                ClassBuilder.sequence(
                        ClassBuilder.field(
                                invokerFieldName,
                                AsmUtil.METHOD_HANDLE_TYPE,
                                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL | Opcodes.ACC_STATIC
                        ),
                        ClassBuilder.field(
                                converterFieldName,
                                AsmUtil.METHOD_HANDLE_TYPE,
                                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL | Opcodes.ACC_STATIC
                        ),
                        ClassBuilder.method(
                                AsmUtil.STATIC_CONSTRUCTOR_NAME,
                                Type.VOID_TYPE,
                                Opcodes.ACC_STATIC | Opcodes.ACC_PUBLIC,
                                CodeBuilder.sequence(
                                        AsmUtil.classData(ClassData.class),
                                        CodeBuilder.insn(Opcodes.DUP),
                                        CodeBuilder.thisField(AsmUtil.VarOperation.STORE, invokerFieldName),
                                        CodeBuilder.thisField(AsmUtil.VarOperation.STORE, converterFieldName)
                                )
                        )
                )
        );

        builders.add(
                ClassBuilder.sequence(
                        ClassBuilder.method(
                                "convert",
                                Type.getType(mutClass),
                                List.of(Type.getType(viewClass)),
                                Opcodes.ACC_PUBLIC,
                                CodeBuilder.sequence(
                                        MethodCall.instance(
                                                AsmUtil.METHOD_HANDLE_TYPE,
                                                CodeBuilder.thisField(
                                                        AsmUtil.VarOperation.LOAD,
                                                        converterFieldName
                                                )
                                        ).add(
                                                Type.getType(viewClass),
                                                CodeBuilder.var(
                                                        AsmUtil.VarOperation.LOAD,
                                                        Variables.parameter(0)
                                                )
                                        ).build(
                                                "invoke",
                                                Type.getType(mutClass),
                                                false
                                        ),
                                        CodeBuilder.ret(AsmUtil.OpKind.OBJECT)
                                )
                        ),
                        ClassBuilder.method(
                                "convert",
                                AsmUtil.OBJECT_TYPE,
                                List.of(AsmUtil.OBJECT_TYPE),
                                Opcodes.ACC_PUBLIC | Opcodes.ACC_BRIDGE,
                                CodeBuilder.sequence(
                                        MethodCall.instanceThis(
                                                thisType
                                        ).add(
                                                Type.getType(viewClass),
                                                CodeBuilder.sequence(
                                                        CodeBuilder.var(
                                                                AsmUtil.VarOperation.LOAD,
                                                                Variables.parameter(0)
                                                        ),
                                                        CodeBuilder.checkCast(viewClass)
                                                )
                                        ).build(
                                                "invoke",
                                                Type.getType(mutClass),
                                                false
                                        ),
                                        CodeBuilder.ret(AsmUtil.OpKind.OBJECT)
                                )
                        )
                )
        );

        builders.add(
                ClassBuilder.sequence(
                        ClassBuilder.method(
                                "invoker",
                                Type.getType(mutClass),
                                List.of(AsmUtil.asArray(mutClass)),
                                Opcodes.ACC_PUBLIC,
                                CodeBuilder.sequence(
                                        MethodCall.instance(
                                                AsmUtil.METHOD_HANDLE_TYPE,
                                                CodeBuilder.thisField(
                                                        AsmUtil.VarOperation.LOAD,
                                                        converterFieldName
                                                )
                                        ).add(
                                                AsmUtil.asArray(mutClass),
                                                CodeBuilder.var(
                                                        AsmUtil.VarOperation.LOAD,
                                                        Variables.parameter(0)
                                                )
                                        ).build(
                                                "invoke",
                                                Type.getType(mutClass),
                                                false
                                        ),
                                        CodeBuilder.ret(AsmUtil.OpKind.OBJECT)
                                )
                        ),
                        ClassBuilder.method(
                                "convert",
                                AsmUtil.OBJECT_TYPE,
                                List.of(AsmUtil.asArray(AsmUtil.OBJECT_TYPE)),
                                Opcodes.ACC_PUBLIC | Opcodes.ACC_BRIDGE,
                                CodeBuilder.sequence(
                                        MethodCall.instanceThis(
                                                thisType
                                        ).add(
                                                AsmUtil.asArray(mutClass),
                                                CodeBuilder.sequence(
                                                        CodeBuilder.var(
                                                                AsmUtil.VarOperation.LOAD,
                                                                Variables.parameter(0)
                                                        ),
                                                        CodeBuilder.checkCast(mutClass)
                                                )
                                        ).build(
                                                "invoke",
                                                Type.getType(mutClass),
                                                false
                                        ),
                                        CodeBuilder.ret(AsmUtil.OpKind.OBJECT)
                                )
                        )
                )
        );

        final byte[] bytes = ClassBuilder.build(
                builders,
                ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS,
                thisType,
                AsmUtil.OBJECT_TYPE,
                List.of(factoryType),
                "<M;V;>L" + factoryType.getInternalName() + "<TM;TV;>"
        );
        try {
            return (EventKey.Factory<Mut, View>) MethodHandleUtil.findConstructor(MethodHandleUtil.defineHidden(bytes, MethodHandles.lookup(), new ClassData(ConverterGenerator.converter(mutClass, viewClass, methods), InvokerGenerator.invoker(mutClass, methods))), MethodType.methodType(void.class)).invoke();
        } catch (final Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public record ClassData(MethodHandle converter, MethodHandle invoker) {
    }

    record Methods(Method mutMethod, Method viewMethod, @Nullable MethodHandle defaultValueFactory,
                   @Nullable MethodHandle resultCombiner) {
    }
}
