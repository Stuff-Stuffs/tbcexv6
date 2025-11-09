package io.github.stuff_stuffs.tbcexv6util.api.asm;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.*;
import org.objectweb.asm.util.CheckClassAdapter;

import java.util.Arrays;
import java.util.List;

public interface ClassBuilder {
    void build(ClassVisitor visitor, Fields fields, Context context);

    static ClassBuilder sequence(final ClassBuilder... builders) {
        return sequence(Arrays.asList(builders));
    }

    static ClassBuilder sequence(final List<ClassBuilder> builders) {
        return (visitor, fields, context) -> {
            for (final ClassBuilder builder : builders) {
                builder.build(visitor, fields, context);
            }
        };
    }

    static ClassBuilder field(final String name, final Type type, final int flags) {
        return (visitor, fields, context) -> {
            fields.add(name, type, (flags & Opcodes.ACC_STATIC) != 0, (flags & Opcodes.ACC_FINAL) != 0);
            visitor.visitField(flags, name, type.getDescriptor(), null, null);
        };
    }

    static ClassBuilder method(final String name, final Type returnType, final int flags, final CodeBuilder builder) {
        return method(name, returnType, List.of(), flags, null, null, builder);
    }

    static ClassBuilder method(final String name, final List<Type> args, final int flags, final CodeBuilder builder) {
        return method(name, Type.VOID_TYPE, args, flags, null, null, builder);
    }

    static ClassBuilder method(final String name, final Type returnType, final List<Type> args, final int flags, final CodeBuilder builder) {
        return method(name, returnType, args, flags, null, null, builder);
    }

    static ClassBuilder method(final String name, final Type returnType, final List<Type> args, final int flags, @Nullable final String signature, @Nullable final String[] exceptions, final CodeBuilder builder) {
        final String desc = Type.getMethodDescriptor(returnType, args.toArray(Type[]::new));
        return (visitor, fields, context) -> {
            final Variables variables = Variables.of(context.thisType, args, flags);
            final Labels labels = new Labels();
            final MethodVisitor mv = visitor.visitMethod(flags, name, desc, signature, exceptions);
            mv.visitCode();
            builder.build(mv, variables, labels, fields, context);
            mv.visitEnd();
            mv.visitMaxs(0, 0);
        };
    }

    static void apply(final List<ClassBuilder> builders, final ClassVisitor visitor, final Context context, final Fields fields) {
        for (final ClassBuilder builder : builders) {
            builder.build(visitor, fields, context);
        }
    }

    static byte[] build(final List<ClassBuilder> builders, final int flags, final Type thisType, final Type superType, final List<Type> interfaces, final String signature) {
        final ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
        final ClassVisitor adapt = new CheckClassAdapter(writer);
        adapt.visit(AsmUtil.VERSION, flags, thisType.getInternalName(), signature, superType.getInternalName(), interfaces.stream().map(Type::getInternalName).toArray(String[]::new));
        apply(builders, adapt, new Context(flags, thisType, superType, interfaces, signature), new Fields());
        return writer.toByteArray();
    }

    record Context(int flags, Type thisType, Type superType, List<Type> interfaces, String signature) {
    }
}
