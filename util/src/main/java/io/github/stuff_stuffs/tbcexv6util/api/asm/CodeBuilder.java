package io.github.stuff_stuffs.tbcexv6util.api.asm;

import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

public interface CodeBuilder {
    CodeBuilder NOOP = (visitor, variables, labels, fields, context) -> {
    };

    void build(MethodVisitor visitor, Variables variables, Labels labels, Fields fields, ClassBuilder.Context context);

    static CodeBuilder typeOfVariable(String variableName, Function<Type, CodeBuilder> factory) {
        return (visitor, variables, labels, fields, context) -> {
            final Type type = variables.type(variableName);
            if (type == Type.VOID_TYPE) {
                throw new RuntimeException("Missing variable with name: " + variableName);
            }
            factory.apply(type).build(visitor, variables, labels, fields, context);
        };
    }

    static CodeBuilder allocateLabel(final Function<String, CodeBuilder> factory) {
        return (visitor, variables, labels, fields, context) -> factory.apply(labels.allocateAuto()).build(visitor, variables, labels, fields, context);
    }

    static CodeBuilder label(final String label) {
        return (visitor, variables, labels, fields, context) -> visitor.visitLabel(labels.get(label, false, true));
    }

    static CodeBuilder go(final String label) {
        return (visitor, variables, labels, fields, context) -> visitor.visitJumpInsn(Opcodes.GOTO, labels.get(label, true, false));
    }

    static CodeBuilder fieldStore(final String name, final CodeBuilder producer) {
        return (visitor, variables, labels, fields, context) -> {
            final Fields.FieldEntry entry = fields.get(name);
            if (!entry.s()) {
                visitor.visitVarInsn(Opcodes.ALOAD, 0);
            }
            producer.build(visitor, variables, labels, fields, context);
            AsmUtil.field(visitor, AsmUtil.VarOperation.STORE, entry.s(), context.thisType().getInternalName(), name, entry.type().getDescriptor());
        };
    }

    static CodeBuilder thisField(final AsmUtil.VarOperation op, final String name) {
        return new CodeBuilder() {
            @Override
            public void build(final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
                final Fields.FieldEntry entry = fields.get(name);
                if (!entry.s()) {
                    visitor.visitVarInsn(Opcodes.ALOAD, 0);
                }
                AsmUtil.field(visitor, op, entry.s(), context.thisType().getInternalName(), name, entry.type().getDescriptor());
            }
        };
    }

    static CodeBuilder field(final AsmUtil.VarOperation op, final String name) {
        return (visitor, variables, labels, fields, context) -> {
            final Fields.FieldEntry entry = fields.get(name);
            AsmUtil.field(visitor, op, entry.s(), context.thisType().getInternalName(), name, entry.type().getDescriptor());
        };
    }

    static CodeBuilder field(final AsmUtil.VarOperation op, final boolean nonInstance, final Class<?> owner, final String name, final Class<?> desc) {
        return field(op, nonInstance, Type.getInternalName(owner), name, Type.getDescriptor(desc));
    }

    static CodeBuilder field(final AsmUtil.VarOperation op, final boolean nonInstance, final String owner, final String name, final Type desc) {
        return field(op, nonInstance, owner, name, desc.getDescriptor());
    }

    static CodeBuilder field(final AsmUtil.VarOperation op, final boolean nonInstance, final String owner, final String name, final String desc) {
        return (visitor, variables, labels, fields, context) -> AsmUtil.field(visitor, op, nonInstance, owner, name, desc);
    }

    static CodeBuilder ret(final AsmUtil.OpKind kind) {
        return insn(AsmUtil.Operation.RET.opcode(kind));
    }

    static CodeBuilder insn(final int opcode) {
        return (visitor, variables, labels, fields, context) -> visitor.visitInsn(opcode);
    }

    static CodeBuilder checkCast(final Class<?> type) {
        if (type.isPrimitive()) {
            throw new UnsupportedOperationException();
        }
        return checkCast(Type.getInternalName(type));
    }

    static CodeBuilder checkCast(final Type type) {
        if (type.getSort() != Type.OBJECT && type.getSort() != Type.ARRAY) {
            throw new UnsupportedOperationException();
        }
        return checkCast(type.getInternalName());
    }

    static CodeBuilder checkCast(final String internalName) {
        return (visitor, variables, labels, fields, context) -> AsmUtil.checkCast(visitor, internalName);
    }

    static CodeBuilder ldc(final String s) {
        return (visitor, variables, labels, fields, context) -> visitor.visitLdcInsn(s);
    }

    static CodeBuilder ldc(final int s) {
        return (visitor, variables, labels, fields, context) -> visitor.visitLdcInsn(s);
    }

    static CodeBuilder ldc(final Type s) {
        final int sort = s.getSort();
        if (sort != Type.OBJECT && sort != Type.ARRAY && sort != Type.METHOD) {
            throw new UnsupportedOperationException();
        }
        return (visitor, variables, labels, fields, context) -> visitor.visitLdcInsn(s);
    }

    static CodeBuilder ldc(final Class<?> s) {
        if (s.isPrimitive()) {
            throw new UnsupportedOperationException();
        }
        return ldc(Type.getType(s));
    }

    static CodeBuilder var(final AsmUtil.VarOperation op, final String name) {
        return (visitor, variables, labels, fields, context) -> {
            final int slot = variables.slot(name);
            if (slot == Variables.NOT_ALLOCATED) {
                throw new RuntimeException();
            }
            final Type type = variables.type(name);
            final AsmUtil.OpKind kind = AsmUtil.OpKind.of(type);
            AsmUtil.var(visitor, op, kind, slot);
        };
    }

    static CodeBuilder allocateVar(final String name, final Type type) {
        return (visitor, variables, labels, fields, context) -> {
            if (!variables.allocate(name, type)) {
                throw new RuntimeException();
            }
        };
    }

    static CodeBuilder allocate(final Type type, final Function<MethodCall, MethodCall> builder) {
        return (visitor, variables, labels, fields, context) -> {
            visitor.visitTypeInsn(Opcodes.NEW, type.getInternalName());
            visitor.visitInsn(Opcodes.DUP);
            builder.apply(MethodCall.instance(type, CodeBuilder.NOOP)).build(AsmUtil.CONSTRUCTOR_NAME, Type.VOID_TYPE, false, Opcodes.INVOKESPECIAL).build(visitor, variables, labels, fields, context);
        };
    }

    static CodeBuilder allocateArray(final Type type, final CodeBuilder length) {
        return (visitor, variables, labels, fields, context) -> {
            length.build(visitor, variables, labels, fields, context);

            final int sort = type.getSort();
            if (sort == Type.OBJECT) {
                visitor.visitTypeInsn(Opcodes.ANEWARRAY, type.getInternalName());
            } else {
                final int s = switch (type.getSort()) {
                    case Type.BOOLEAN -> Opcodes.T_BOOLEAN;
                    case Type.CHAR -> Opcodes.T_CHAR;
                    case Type.FLOAT -> Opcodes.T_FLOAT;
                    case Type.DOUBLE -> Opcodes.T_DOUBLE;
                    case Type.BYTE -> Opcodes.T_BYTE;
                    case Type.SHORT -> Opcodes.T_SHORT;
                    case Type.INT -> Opcodes.T_INT;
                    case Type.LONG -> Opcodes.T_LONG;
                    default -> throw new RuntimeException();
                };
                visitor.visitIntInsn(Opcodes.NEWARRAY, s);
            }
        };
    }

    static CodeBuilder wrapChild(final boolean clearVars, final boolean clearLabels, final CodeBuilder codeBuilder) {
        return (visitor, variables, labels, fields, context) -> {
            if (clearVars) {
                variables = variables.child(true, true, Set.of());
            }
            if (clearLabels) {
                labels = new Labels();
            }
            codeBuilder.build(visitor, variables, labels, fields, context);
        };
    }

    static CodeBuilder isolateChild(final CodeBuilder codeBuilder) {
        return (visitor, variables, labels, fields, context) -> {
            AsmUtil.isolate(codeBuilder, visitor, variables, labels, fields, context);
        };
    }

    static CodeBuilder op(final AsmUtil.Operation op, final AsmUtil.OpKind kind) {
        return (visitor, variables, labels, fields, context) -> AsmUtil.op(visitor, op, kind);
    }

    static CodeBuilder tryCatch(final CodeBuilder code, final CodeBuilder exc, final String exceptionName, final boolean merged) {
        return (visitor, variables, labels, fields, context) -> {
            final String start = labels.allocateAuto();
            final String end = labels.allocateAuto();
            final String cat = labels.allocateAuto();
            final String after = merged ? labels.allocateAuto() : "";

            visitor.visitTryCatchBlock(labels.get(start, true, false), labels.get(end, true, false), labels.get(cat, true, false), exceptionName);
            visitor.visitLabel(labels.get(start, false, true));

            AsmUtil.isolate(code, visitor, variables, labels, fields, context);

            if (merged) {
                visitor.visitJumpInsn(Opcodes.GOTO, labels.get(after, true, false));
            }

            visitor.visitLabel(labels.get(end, false, true));
            visitor.visitLabel(labels.get(cat, false, true));

            AsmUtil.isolate(exc, visitor, variables, labels, fields, context);

            if (merged) {
                visitor.visitLabel(labels.get(after, false, true));
            }
        };
    }

    static CodeBuilder ifNotNull(final CodeBuilder success, final CodeBuilder fail, final boolean merge) {
        return new CodeBuilder() {
            @Override
            public void build(final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
                final String ls = labels.allocateAuto();
                final String lf = labels.allocateAuto();
                final String end = merge ? labels.allocateAuto() : "";

                visitor.visitJumpInsn(Opcodes.IFNONNULL, labels.get(ls, true, false));

                visitor.visitLabel(labels.get(lf, false, true));
                AsmUtil.isolate(fail, visitor, variables, labels, fields, context);
                if (merge) {
                    visitor.visitJumpInsn(Opcodes.GOTO, labels.get(end, true, false));
                }

                visitor.visitLabel(labels.get(ls, false, true));
                AsmUtil.isolate(success, visitor, variables, labels, fields, context);

                if (merge) {
                    visitor.visitLabel(labels.get(end, false, true));
                }
            }
        };
    }

    static CodeBuilder ifElse(final AsmUtil.Comparison comparison, final AsmUtil.OpKind kind, final CodeBuilder success, final CodeBuilder fail, final boolean merge) {
        if (kind == AsmUtil.OpKind.VOID) {
            throw new UnsupportedOperationException();
        }
        if (kind == AsmUtil.OpKind.OBJECT && comparison != AsmUtil.Comparison.EQ && comparison != AsmUtil.Comparison.NE) {
            throw new UnsupportedOperationException();
        }
        return (visitor, variables, labels, fields, context) -> {
            final String ls = labels.allocateAuto();
            final String lf = labels.allocateAuto();
            final String end = merge ? labels.allocateAuto() : "";

            final boolean nanGreater = comparison == AsmUtil.Comparison.LE || comparison == AsmUtil.Comparison.LT;
            //Prepare
            switch (kind) {
                case FLOAT -> visitor.visitInsn(nanGreater ? Opcodes.FCMPG : Opcodes.FCMPL);
                case DOUBLE -> visitor.visitInsn(nanGreater ? Opcodes.DCMPG : Opcodes.DCMPL);
                case LONG -> visitor.visitInsn(Opcodes.LCMP);
            }

            //Execute
            switch (kind) {
                case INT ->
                        visitor.visitJumpInsn(AsmUtil.Comparison.intOpcode(comparison, false), labels.get(ls, true, false));
                case OBJECT ->
                        visitor.visitJumpInsn(comparison == AsmUtil.Comparison.EQ ? Opcodes.IF_ACMPEQ : Opcodes.IF_ACMPNE, labels.get(ls, true, false));
                default ->
                        visitor.visitJumpInsn(AsmUtil.Comparison.intOpcode(comparison, true), labels.get(ls, true, false));
            }

            visitor.visitLabel(labels.get(lf, false, true));
            AsmUtil.isolate(fail, visitor, variables, labels, fields, context);
            if (merge) {
                visitor.visitJumpInsn(Opcodes.GOTO, labels.get(end, true, false));
            }

            visitor.visitLabel(labels.get(ls, false, true));
            AsmUtil.isolate(success, visitor, variables, labels, fields, context);


            if (merge) {
                visitor.visitLabel(labels.get(end, false, true));
            }
        };
    }

    static CodeBuilder jump(final int opCode, final String labelName) {
        return new CodeBuilder() {
            @Override
            public void build(final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
                final Label label = labels.get(labelName, true, false);
                if (label == null) {
                    throw new RuntimeException();
                }
                visitor.visitJumpInsn(opCode, label);
            }
        };
    }

    static CodeBuilder wrap(final Consumer<MethodVisitor> consumer) {
        return (visitor, variables, labels, fields, context) -> consumer.accept(visitor);
    }

    static CodeBuilder sequence(final CodeBuilder... builders) {
        return sequence(Arrays.asList(builders));
    }

    static CodeBuilder sequence(final List<CodeBuilder> builders) {
        return (visitor, variables, labels, fields, context) -> apply(builders, visitor, variables, labels, fields, context);
    }

    static void apply(final List<CodeBuilder> builders, final MethodVisitor visitor, final Variables variables, final Labels labels, final Fields fields, final ClassBuilder.Context context) {
        for (final CodeBuilder builder : builders) {
            builder.build(visitor, variables, labels, fields, context);
        }
    }
}
