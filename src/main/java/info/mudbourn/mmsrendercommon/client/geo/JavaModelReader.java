package info.mudbourn.mmsrendercommon.client.geo;

import info.mudbourn.mmsrendercommon.client.pack.SourcePacks;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class JavaModelReader {

    private static final Logger LOGGER = LoggerFactory.getLogger(JavaModelReader.class);

    private static final String BUILDERS = "net/minecraft/client/model/geom/builders/";
    private static final String CUBE_DEFORMATION = BUILDERS + "CubeDeformation";
    private static final String CUBE_LIST_BUILDER = BUILDERS + "CubeListBuilder";
    private static final String LAYER_DEFINITION = BUILDERS + "LayerDefinition";
    private static final String MESH_DEFINITION = BUILDERS + "MeshDefinition";
    private static final String PART_DEFINITION = BUILDERS + "PartDefinition";
    private static final String PART_POSE = "net/minecraft/client/model/geom/PartPose";

    private static final String BODY_LAYER = "createBodyLayer";
    private static final String HAT = "hat";
    private static final String HEAD = "head";

    private static final class Pending {

        private Object value;
    }

    private JavaModelReader() {
    }

    public static Optional<LayerDefinition> humanoid(Identifier classFile) {
        try {
            byte[] bytes = SourcePacks.read(classFile);
            return bytes == null ? Optional.empty() : Optional.of(read(bytes));
        } catch (RuntimeException exception) {
            LOGGER.warn("Could not read model class {}", classFile, exception);
            return Optional.empty();
        }
    }

    private static LayerDefinition read(byte[] classFile) {
        ClassNode node = new ClassNode();
        new ClassReader(classFile).accept(node, ClassReader.SKIP_FRAMES);
        for (MethodNode method : node.methods) {
            if (method.name.equals(BODY_LAYER) && (method.access & Opcodes.ACC_STATIC) != 0) {
                return interpret(method);
            }
        }
        throw new IllegalArgumentException("No static " + BODY_LAYER + " in " + node.name);
    }

    private static LayerDefinition interpret(MethodNode method) {
        Deque<Object> stack = new ArrayDeque<>();
        Map<Integer, Object> locals = new HashMap<>();
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            int opcode = insn.getOpcode();
            if (opcode < 0) {
                continue;
            }
            switch (insn) {
                case InsnNode simple -> {
                    if (simple.getOpcode() == Opcodes.ARETURN) {
                        return (LayerDefinition) unwrap(stack.pop());
                    }
                    simpleInsn(simple.getOpcode(), stack);
                }
                case IntInsnNode push when opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH ->
                        stack.push(push.operand);
                case LdcInsnNode ldc -> stack.push(ldc.cst);
                case VarInsnNode var when opcode == Opcodes.ASTORE -> locals.put(var.var, stack.pop());
                case VarInsnNode var when opcode == Opcodes.ALOAD -> stack.push(locals.get(var.var));
                case TypeInsnNode type when opcode == Opcodes.NEW -> stack.push(new Pending());
                case MethodInsnNode call -> invoke(call, stack);
                default -> throw unsupported(insn);
            }
        }
        throw new IllegalArgumentException("createBodyLayer returns nothing");
    }

    private static void simpleInsn(int opcode, Deque<Object> stack) {
        switch (opcode) {
            case Opcodes.ICONST_M1, Opcodes.ICONST_0, Opcodes.ICONST_1, Opcodes.ICONST_2,
                 Opcodes.ICONST_3, Opcodes.ICONST_4, Opcodes.ICONST_5 -> stack.push(opcode - Opcodes.ICONST_0);
            case Opcodes.FCONST_0, Opcodes.FCONST_1, Opcodes.FCONST_2 ->
                    stack.push((float) (opcode - Opcodes.FCONST_0));
            case Opcodes.I2F -> stack.push(((Integer) stack.pop()).floatValue());
            case Opcodes.DUP -> stack.push(stack.peek());
            default -> throw new IllegalArgumentException("Unsupported opcode " + opcode);
        }
    }

    private static void invoke(MethodInsnNode call, Deque<Object> stack) {
        Type[] types = Type.getArgumentTypes(call.desc);
        Object[] args = new Object[types.length];
        for (int i = types.length - 1; i >= 0; i--) {
            args[i] = unwrap(stack.pop());
        }
        String key = call.owner + "." + call.name + call.desc;
        if (call.getOpcode() == Opcodes.INVOKESPECIAL) {
            constructed(key, args, (Pending) stack.pop());
            return;
        }
        Object receiver = call.getOpcode() == Opcodes.INVOKESTATIC ? null : unwrap(stack.pop());
        stack.push(call(key, receiver, args));
    }

    private static void constructed(String key, Object[] args, Pending target) {
        target.value = switch (key) {
            case CUBE_DEFORMATION + ".<init>(F)V" -> new CubeDeformation((Float) args[0]);
            case MESH_DEFINITION + ".<init>()V" -> new MeshDefinition();
            default -> throw new IllegalArgumentException("Unsupported constructor " + key);
        };
    }

    private static Object call(String key, Object receiver, Object[] args) {
        return switch (key) {
            case CUBE_LIST_BUILDER + ".create()L" + CUBE_LIST_BUILDER + ";" -> CubeListBuilder.create();
            case CUBE_LIST_BUILDER + ".texOffs(II)L" + CUBE_LIST_BUILDER + ";" ->
                    ((CubeListBuilder) receiver).texOffs((Integer) args[0], (Integer) args[1]);
            case CUBE_LIST_BUILDER + ".mirror()L" + CUBE_LIST_BUILDER + ";" ->
                    ((CubeListBuilder) receiver).mirror();
            case CUBE_LIST_BUILDER + ".mirror(Z)L" + CUBE_LIST_BUILDER + ";" ->
                    ((CubeListBuilder) receiver).mirror((Integer) args[0] != 0);
            case CUBE_LIST_BUILDER + ".addBox(FFFFFFL" + CUBE_DEFORMATION + ";)L" + CUBE_LIST_BUILDER + ";" ->
                    ((CubeListBuilder) receiver).addBox(
                            (Float) args[0],
                            (Float) args[1],
                            (Float) args[2],
                            (Float) args[3],
                            (Float) args[4],
                            (Float) args[5],
                            (CubeDeformation) args[6]
                    );
            case PART_POSE + ".offset(FFF)L" + PART_POSE + ";" ->
                    PartPose.offset((Float) args[0], (Float) args[1], (Float) args[2]);
            case PART_POSE + ".offsetAndRotation(FFFFFF)L" + PART_POSE + ";" ->
                    PartPose.offsetAndRotation(
                            (Float) args[0],
                            (Float) args[1],
                            (Float) args[2],
                            (Float) args[3],
                            (Float) args[4],
                            (Float) args[5]
                    );
            case MESH_DEFINITION + ".getRoot()L" + PART_DEFINITION + ";" -> ((MeshDefinition) receiver).getRoot();
            case PART_DEFINITION + ".addOrReplaceChild(Ljava/lang/String;L" + CUBE_LIST_BUILDER
                    + ";L" + PART_POSE + ";)L" + PART_DEFINITION + ";" ->
                    ((PartDefinition) receiver).addOrReplaceChild(
                            (String) args[0],
                            (CubeListBuilder) args[1],
                            (PartPose) args[2]
                    );
            case LAYER_DEFINITION + ".create(L" + MESH_DEFINITION + ";II)L" + LAYER_DEFINITION + ";" ->
                    humanoidLayer((MeshDefinition) args[0], (Integer) args[1], (Integer) args[2]);
            default -> throw new IllegalArgumentException("Unsupported call " + key);
        };
    }

    private static LayerDefinition humanoidLayer(MeshDefinition mesh, int width, int height) {
        PartDefinition root = mesh.getRoot();
        PartDefinition hat = root.getChild(HAT);
        if (hat != null) {
            root.getChild(HEAD).addOrReplaceChild(HAT, hat.transformed(pose -> PartPose.ZERO));
            root.getChildren().removeIf(part -> part.getKey().equals(HAT));
        }
        return LayerDefinition.create(mesh, width, height);
    }

    private static Object unwrap(Object value) {
        return value instanceof Pending pending ? pending.value : value;
    }

    private static IllegalArgumentException unsupported(AbstractInsnNode insn) {
        return new IllegalArgumentException(
                "Unsupported instruction " + insn.getClass().getSimpleName() + " " + insn.getOpcode()
        );
    }
}
