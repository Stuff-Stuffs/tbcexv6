package io.github.stuff_stuffs.tbcexv6util.api.asm;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class AsmUtil {
    public static final int VERSION = Opcodes.V21;
    public static final String CONSTRUCTOR_NAME = "<init>";
    public static final String STATIC_CONSTRUCTOR_NAME = "<clinit>";

    public static final Type OBJECT_TYPE = Type.getType(Object.class);
    public static final String OBJECT_NAME = OBJECT_TYPE.getInternalName();
    public static final String OBJECT_DESC = OBJECT_TYPE.getDescriptor();

    public static final Type CLASS_TYPE = Type.getType(Class.class);
    public static final String CLASS_NAME = CLASS_TYPE.getInternalName();
    public static final String CLASS_DESC = CLASS_TYPE.getDescriptor();

    public static final Type STRING_TYPE = Type.getType(String.class);
    public static final String STRING_NAME = STRING_TYPE.getInternalName();
    public static final String STRING_DESC = STRING_TYPE.getDescriptor();

    public static final Type METHOD_HANDLE_TYPE = Type.getType(MethodHandle.class);
    public static final String METHOD_HANDLE_DESC = METHOD_HANDLE_TYPE.getDescriptor();
    public static final String METHOD_HANDLE_NAME = METHOD_HANDLE_TYPE.getInternalName();

    public static final Type HANDLE_LOOKUP_TYPE = Type.getType(MethodHandles.Lookup.class);
    public static final String HANDLE_LOOKUP_DESC = METHOD_HANDLE_TYPE.getDescriptor();
    public static final String HANDLE_LOOKUP_NAME = METHOD_HANDLE_TYPE.getInternalName();

    public static final Type FUNCTION_TYPE = Type.getType(Function.class);
    public static final String FUNCTION_TYPE_DESC = FUNCTION_TYPE.getDescriptor();
    public static final String FUNCTION_TYPE_NAME = FUNCTION_TYPE.getInternalName();
    public static final String FUNCTION_METHOD_NAME = "apply";
    public static final String FUNCTION_INVOKE_TYPE_DESC = Type.getMethodDescriptor(OBJECT_TYPE, OBJECT_TYPE);
    public static final MethodCall.Built FUNCTION_CALL = MethodCall.instanceThis(
            FUNCTION_TYPE
    ).add(
            AsmUtil.OBJECT_TYPE,
            CodeBuilder.NOOP
    ).build(
            AsmUtil.FUNCTION_METHOD_NAME,
            AsmUtil.OBJECT_TYPE,
            true
    );

    public static final Type BI_FUNCTION_TYPE = Type.getType(BiFunction.class);
    public static final String BI_FUNCTION_TYPE_DESC = BI_FUNCTION_TYPE.getDescriptor();
    public static final String BI_FUNCTION_TYPE_NAME = BI_FUNCTION_TYPE.getInternalName();
    public static final String BI_FUNCTION_METHOD_NAME = "apply";
    public static final String BI_FUNCTION_INVOKE_TYPE_DESC = Type.getMethodDescriptor(OBJECT_TYPE, OBJECT_TYPE, OBJECT_TYPE);
    public static final MethodCall.Built BI_FUNCTION_CALL = MethodCall.instanceThis(
            BI_FUNCTION_TYPE
    ).add(
            AsmUtil.OBJECT_TYPE,
            CodeBuilder.NOOP
    ).add(
            AsmUtil.OBJECT_TYPE,
            CodeBuilder.NOOP
    ).build(
            AsmUtil.BI_FUNCTION_METHOD_NAME,
            AsmUtil.OBJECT_TYPE,
            true
    );

    public static final Type BI_CONSUMER_TYPE = Type.getType(BiConsumer.class);
    public static final String BI_CONSUMER_TYPE_DESC = BI_CONSUMER_TYPE.getDescriptor();
    public static final String BI_CONSUMER_TYPE_NAME = BI_CONSUMER_TYPE.getInternalName();
    public static final String BI_CONSUMER_METHOD_NAME = "accept";
    public static final String BI_CONSUMER_INVOKE_TYPE_DESC = Type.getMethodDescriptor(Type.VOID_TYPE, OBJECT_TYPE, OBJECT_TYPE);
    public static final MethodCall.Built BI_CONSUMER_CALL = MethodCall.instanceThis(
            BI_CONSUMER_TYPE
    ).add(
            AsmUtil.OBJECT_TYPE,
            CodeBuilder.NOOP
    ).add(
            AsmUtil.OBJECT_TYPE,
            CodeBuilder.NOOP
    ).build(
            BI_CONSUMER_METHOD_NAME,
            Type.VOID_TYPE,
            true
    );
    public static final MethodCall.Built RETRIEVE_LOOKUP = MethodCall.noArgStatic(MethodHandles.class).build("lookup", AsmUtil.HANDLE_LOOKUP_TYPE, false);

    public static Type asArray(Class<?> type) {
        return Type.getType("[" + Type.getInternalName(type));
    }

    public static Type asArray(Type type) {
        return Type.getType("[" + type.getInternalName());
    }

    public static CodeBuilder classData(Class<?> type) {
        return CodeBuilder.sequence(
                MethodCall.noArgStatic(MethodHandles.class).add(RETRIEVE_LOOKUP).add(AsmUtil.STRING_TYPE, CodeBuilder.ldc("_")).add(AsmUtil.CLASS_TYPE, CodeBuilder.ldc(type)).build("classData", AsmUtil.OBJECT_TYPE, false),
                CodeBuilder.checkCast(type)
        );
    }

    public static void addField(final ClassVisitor visitor, final int flags, final String name, final String desc) {
        visitor.visitField(flags, name, desc, null, null);
    }

    public static void isolate(final CodeBuilder child, final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
        final Variables childVars = variables.child();
        final Labels childLabels = labels.child();
        child.build(visitor, childVars, childLabels, fields, context);
    }

    public static void field(final MethodVisitor visitor, final AsmUtil.VarOperation op, final boolean nonInstance, final String owner, final String name, final String desc) {
        final int opcode;
        if (op == AsmUtil.VarOperation.LOAD) {
            opcode = nonInstance ? Opcodes.GETSTATIC : Opcodes.GETFIELD;
        } else {
            opcode = nonInstance ? Opcodes.PUTSTATIC : Opcodes.PUTFIELD;
        }
        visitor.visitFieldInsn(opcode, owner, name, desc);
    }

    public static void var(final MethodVisitor visitor, final VarOperation op, final OpKind kind, final int slot) {
        visitor.visitVarInsn(op.opcode(kind), slot);
    }

    public static void op(final MethodVisitor visitor, final Operation op, final OpKind kind) {
        if (!op.supports(kind)) {
            throw new UnsupportedOperationException();
        }
        visitor.visitInsn(op.opcode(kind));
    }

    public static void checkCast(final MethodVisitor visitor, final String internalName) {
        visitor.visitTypeInsn(Opcodes.CHECKCAST, internalName);
    }

    public enum OpKind {
        INT(Type.INT, Opcodes.IRETURN),
        FLOAT(Type.FLOAT, Opcodes.FRETURN),
        LONG(Type.LONG, Opcodes.LRETURN),
        DOUBLE(Type.DOUBLE, Opcodes.DRETURN),
        OBJECT(Type.OBJECT, Opcodes.ARETURN),
        VOID(Type.VOID, Opcodes.RETURN);
        private final int id;
        private final int offset;

        public static final int ALL_OPCODE_KINDS = INT.flag() | FLOAT.flag() | LONG.flag() | DOUBLE.flag() | OBJECT.flag() | VOID.flag();
        public static final int INHABITED_OPCODE_KINDS = ALL_OPCODE_KINDS & ~VOID.flag();
        public static final int NUMERIC_OPCODE_KINDS = INHABITED_OPCODE_KINDS & ~OBJECT.flag();
        public static final int INTEGRAL_OPCODE_KINDS = NUMERIC_OPCODE_KINDS & ~(FLOAT.flag() | DOUBLE.flag());

        OpKind(final int id, final int ret) {
            this.id = id;
            offset = ret - Opcodes.IRETURN;
        }

        public int id() {
            return id;
        }

        public int flag() {
            return 1 << id;
        }

        public int offset() {
            return offset;
        }

        public static OpKind of(final Type type) {
            final int sort = type.getSort();
            if (sort == Type.VOID) {
                return VOID;
            }
            if (sort <= Type.INT) {
                return INT;
            }
            if (sort == Type.FLOAT) {
                return FLOAT;
            }
            if (sort == Type.LONG) {
                return LONG;
            }
            if (sort == Type.DOUBLE) {
                return DOUBLE;
            }
            if (sort == Type.ARRAY || sort == Type.OBJECT) {
                return OBJECT;
            }
            throw new UnsupportedOperationException();
        }
    }

    public enum VarOperation {
        LOAD(OpKind.INHABITED_OPCODE_KINDS, Opcodes.ILOAD),
        STORE(OpKind.INHABITED_OPCODE_KINDS, Opcodes.ISTORE);
        private final int supported;
        private final int base;

        VarOperation(final int supported, final int base) {
            this.supported = supported;
            this.base = base;
        }

        public boolean supports(final OpKind kind) {
            return (supported & kind.flag()) != 0;
        }

        public int opcode(final OpKind kind) {
            if (!supports(kind)) {
                throw new UnsupportedOperationException();
            }
            return base + kind.offset();
        }
    }

    public enum Operation {
        ADD(OpKind.NUMERIC_OPCODE_KINDS, Opcodes.IADD),
        SUB(OpKind.NUMERIC_OPCODE_KINDS, Opcodes.ISUB),
        MUL(OpKind.NUMERIC_OPCODE_KINDS, Opcodes.IMUL),
        DIV(OpKind.NUMERIC_OPCODE_KINDS, Opcodes.IDIV),
        NEG(OpKind.NUMERIC_OPCODE_KINDS, Opcodes.INEG),
        SHL(OpKind.INTEGRAL_OPCODE_KINDS, Opcodes.ISHL),
        SHR(OpKind.INTEGRAL_OPCODE_KINDS, Opcodes.ISHR),
        AND(OpKind.INTEGRAL_OPCODE_KINDS, Opcodes.IAND),
        OR(OpKind.INTEGRAL_OPCODE_KINDS, Opcodes.IOR),
        XOR(OpKind.INTEGRAL_OPCODE_KINDS, Opcodes.IXOR),
        RET(OpKind.ALL_OPCODE_KINDS, Opcodes.IRETURN);
        private final int supported;
        private final int base;

        Operation(final int supported, final int base) {
            this.supported = supported;
            this.base = base;
        }

        public boolean supports(final OpKind kind) {
            return (supported & kind.flag()) != 0;
        }

        public int opcode(final OpKind kind) {
            if (!supports(kind)) {
                throw new UnsupportedOperationException();
            }
            return base + kind.offset();
        }
    }

    public enum Comparison {
        EQ,
        NE,
        LT,
        GT,
        LE,
        GE;

        public boolean single(final OpKind kind) {
            return kind == OpKind.INT;
        }

        public static int intOpcode(final Comparison comparison, final boolean zeroCompare) {
            final int op = switch (comparison) {
                case EQ -> Opcodes.IFEQ;
                case NE -> Opcodes.IFNE;
                case LT -> Opcodes.IFLT;
                case GT -> Opcodes.IFGT;
                case LE -> Opcodes.IFLE;
                case GE -> Opcodes.IFGE;
            };
            final int offset = zeroCompare ? 0 : Opcodes.IF_ICMPEQ - Opcodes.IFEQ;
            return op + offset;
        }
    }

    private AsmUtil() {
    }
}
