package io.github.stuff_stuffs.tbcexv6util.api.asm;

import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.util.Arrays;
import java.util.List;

public final class MethodCall {
    private static final CallStackEntry[] EMPTY_ARR = new CallStackEntry[0];
    private final CallStackEntry[] stack;
    private final Type owner;
    private final boolean instance;

    private MethodCall(final CallStackEntry[] stack, final Type owner, final boolean instance) {
        this.stack = stack;
        this.owner = owner;
        this.instance = instance;
    }

    public static MethodCall instanceThis(final Class<?> owner) {
        return instance(owner, CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.THIS));
    }

    public static MethodCall instanceThis(final Type owner) {
        return instance(owner, CodeBuilder.var(AsmUtil.VarOperation.LOAD, Variables.THIS));
    }

    public static MethodCall instance(final Class<?> owner, final CodeBuilder producer) {
        return instance(Type.getType(owner), producer);
    }

    public static MethodCall instance(final Type owner, final CodeBuilder producer) {
        return new MethodCall(new CallStackEntry[]{new CallStackEntry(List.of(owner), producer)}, owner, true);
    }

    public static MethodCall noArgStatic(final Class<?> owner) {
        return noArgStatic(Type.getType(owner));
    }

    public static MethodCall noArgStatic(final Type owner) {
        return new MethodCall(EMPTY_ARR, owner, false);
    }

    public MethodCall add(final Built chained) {
        return add(chained.returnType, chained);
    }

    public MethodCall add(final Type type, final CodeBuilder producer) {
        final int length = stack.length;
        final CallStackEntry[] entries = Arrays.copyOf(stack, length + 1);
        entries[length] = new CallStackEntry(List.of(type), producer);
        return new MethodCall(entries, owner, instance);
    }

    public MethodCall add(final List<Type> types, final CodeBuilder producer) {
        final int length = stack.length;
        final CallStackEntry[] entries = Arrays.copyOf(stack, length + 1);
        entries[length] = new CallStackEntry(types, producer);
        return new MethodCall(entries, owner, instance);
    }

    public Built build(final String name, final Type returnType, final boolean ownerInterface, final int opcode) {
        return new Built(owner.getInternalName(), name, ownerInterface, returnType, stack, opcode, instance);
    }

    public Built build(final String name, final Type returnType, final boolean ownerInterface) {
        final int opcode;
        if (instance) {
            opcode = ownerInterface ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL;
        } else {
            opcode = Opcodes.INVOKESTATIC;
        }
        return new Built(owner.getInternalName(), name, ownerInterface, returnType, stack, opcode, instance);
    }

    public Built buildSuper(final String superType, final String name, final Type returnType) {
        return new Built(superType, name, false, returnType, stack, Opcodes.INVOKESPECIAL, instance);
    }

    public Built buildSuperInit() {
        return buildSuper(owner.getInternalName(), AsmUtil.CONSTRUCTOR_NAME, Type.VOID_TYPE);
    }

    public static final class Built implements CodeBuilder {
        private final String owner;
        private final String name;
        private final boolean ownerInterface;
        private final Type[] flattenedArgs;
        private final Type returnType;
        private final CallStackEntry[] stack;
        private final int opcode;
        private final String desc;
        private final boolean skipFirstEntry;

        private Built(final String owner, final String name, final boolean ownerInterface, final Type returnType, final CallStackEntry[] stack, final int opcode, final boolean skipFirstEntry) {
            this.owner = owner;
            this.name = name;
            this.ownerInterface = ownerInterface;
            flattenedArgs = Arrays.stream(stack, skipFirstEntry ? 1 : 0, stack.length).flatMap(entry -> entry.types.stream()).toArray(Type[]::new);
            this.returnType = returnType;
            this.stack = stack;
            this.opcode = opcode;
            desc = Type.getMethodDescriptor(returnType, flattenedArgs);
            this.skipFirstEntry = skipFirstEntry;
        }

        private Built(final String owner, final String name, final boolean ownerInterface, final Type[] flattenedArgs, final Type returnType, final CallStackEntry[] stack, final int opcode, final String desc, final boolean skipFirstEntry) {
            this.owner = owner;
            this.name = name;
            this.ownerInterface = ownerInterface;
            this.flattenedArgs = flattenedArgs;
            this.returnType = returnType;
            this.stack = stack;
            this.opcode = opcode;
            this.desc = desc;
            this.skipFirstEntry = skipFirstEntry;
        }

        public String owner() {
            return owner;
        }

        public int argCount() {
            return flattenedArgs.length - (skipFirstEntry ? 1 : 0);
        }

        public Type arg(final int index) {
            return flattenedArgs[index + (skipFirstEntry ? 1 : 0)];
        }

        public Type returnType() {
            return returnType;
        }

        public boolean ownerInterface() {
            return ownerInterface;
        }

        public String desc() {
            return desc;
        }

        public int opcode() {
            return opcode;
        }

        @Override
        public void build(final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
            for (final CallStackEntry entry : stack) {
                AsmUtil.isolate(entry.producer, visitor, variables, labels, fields, context);
            }
            visitor.visitMethodInsn(opcode, owner, name, desc, ownerInterface);
        }

        public Built replaceSelfProducer(final CodeBuilder producer) {
            if (!skipFirstEntry) {
                throw new UnsupportedOperationException();
            }
            return replaceProducer0(0, producer);
        }

        public Built replaceProducer(final int index, final CodeBuilder producer) {
            return replaceProducer0(index + (skipFirstEntry ? 1 : 0), producer);
        }

        private Built replaceProducer0(final int index, final CodeBuilder producer) {
            final CallStackEntry[] copy = Arrays.copyOf(stack, stack.length);
            copy[index] = new CallStackEntry(copy[index].types, producer);
            return new Built(owner, name, ownerInterface, flattenedArgs, returnType, copy, opcode, desc, true);
        }
    }

    private record CallStackEntry(List<Type> types, CodeBuilder producer) {
    }
}
