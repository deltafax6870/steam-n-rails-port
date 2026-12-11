package portchecks;

import com.railwayteam.railways.util.HandcarSyncCodec;
import com.railwayteam.railways.util.NbtCompat;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.*;
import net.minecraft.network.codec.StreamCodec;

public final class CorePortChecks {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static final class TrainState {
        final int id;
        boolean handcar;
        TrainState(int id, boolean handcar) { this.id = id; this.handcar = handcar; }
    }
    public static void main(String[] args) {
        StreamCodec<ByteBuf, TrainState> parent = new StreamCodec<>() {
            @Override public TrainState decode(ByteBuf buffer) { return new TrainState(buffer.readInt(), false); }
            @Override public void encode(ByteBuf buffer, TrainState state) { buffer.writeInt(state.id); }
        };
        var codec = HandcarSyncCodec.appendFlag(parent, value -> value.handcar, (value, flag) -> value.handcar = flag);
        ByteBuf buffer = Unpooled.buffer();
        try {
            codec.encode(buffer, new TrainState(123, true));
            codec.encode(buffer, new TrainState(456, false));
            var first = codec.decode(buffer);
            var second = codec.decode(buffer);
            require(first.id == 123 && first.handcar, "handcar round trip");
            require(second.id == 456 && !second.handcar, "ordinary train round trip");
            require(!buffer.isReadable(), "packet framing must remain aligned");
        } finally { buffer.release(); }
        CompoundTag tag = new CompoundTag();
        tag.putInt("number", 7);
        tag.putString("text", "value");
        require(NbtCompat.contains(tag, "number", Tag.TAG_INT), "exact numeric type");
        require(NbtCompat.contains(tag, "number", NbtCompat.ANY_NUMERIC), "any numeric type");
        require(!NbtCompat.contains(tag, "text", NbtCompat.ANY_NUMERIC), "reject nonnumeric type");
        require(!NbtCompat.contains(tag, "absent", Tag.TAG_INT), "missing field");
        ListTag values = new ListTag();
        values.add(new CompoundTag());
        tag.put("values", values);
        require(NbtCompat.list(tag, "values", Tag.TAG_COMPOUND).size() == 1, "matching list type");
        require(NbtCompat.list(tag, "values", Tag.TAG_STRING).isEmpty(), "wrong list element type");
        require(NbtCompat.list(tag, "absent", Tag.TAG_COMPOUND).isEmpty(), "missing list default");
        java.util.UUID id = java.util.UUID.fromString("00000000-0000-0000-0000-000000000123");
        NbtCompat.putUuid(tag, "identity", id);
        require(NbtCompat.hasUuid(tag, "identity") && NbtCompat.uuid(tag, "identity").equals(id), "UUID round trip");
        require(!NbtCompat.hasUuid(tag, "absent"), "missing UUID is not valid");
        var position = new net.minecraft.core.BlockPos(-123, 256, 456);
        require(NbtCompat.readBlockPos(NbtCompat.writeBlockPos(position)).equals(position), "legacy block position round trip");
        vertexChecks();
        var fallbackCalls = new java.util.concurrent.atomic.AtomicInteger();
        require(com.railwayteam.railways.util.InteractionCompat.useParent(() -> net.minecraft.world.InteractionResult.SUCCESS,
                () -> { fallbackCalls.incrementAndGet(); return net.minecraft.world.InteractionResult.PASS; }) == net.minecraft.world.InteractionResult.SUCCESS,
                "successful item interaction is authoritative");
        require(fallbackCalls.get() == 0, "successful interaction must not run empty-hand fallback");
        require(com.railwayteam.railways.util.InteractionCompat.useParent(() -> net.minecraft.world.InteractionResult.TRY_WITH_EMPTY_HAND,
                () -> { fallbackCalls.incrementAndGet(); return net.minecraft.world.InteractionResult.CONSUME; }) == net.minecraft.world.InteractionResult.CONSUME,
                "explicit empty-hand fallback");
        require(com.railwayteam.railways.util.InteractionCompat.useParent(() -> net.minecraft.world.InteractionResult.FAIL,
                () -> { fallbackCalls.incrementAndGet(); return net.minecraft.world.InteractionResult.SUCCESS; }) == net.minecraft.world.InteractionResult.FAIL,
                "failed item interaction remains denied");
        require(fallbackCalls.get() == 1, "failure must not invoke fallback");
        bufferTransformChecks();
        quadCropChecks();
        shapeCodecChecks();
        capEquipmentChecks();
        containerFactoryChecks();
        for (var shape : java.util.List.of(com.simibubi.create.content.trains.track.TrackShape.XO,
                com.simibubi.create.content.trains.track.TrackShape.ZO, com.simibubi.create.content.trains.track.TrackShape.PD,
                com.simibubi.create.content.trains.track.TrackShape.ND)) {
            var a = new net.minecraft.world.phys.Vec3(0.2, 0.4, 0.6);
            var b = new net.minecraft.world.phys.Vec3(0.8, 0.1, 0.3);
            var identity = com.railwayteam.railways.client.TrackSlopeTransform.create(shape, 0);
            require(identity.apply(a).distanceTo(a) < 0.000001, "zero-angle track transform");
            for (double angle : new double[] {-30, 10, 30}) {
                var rotation = com.railwayteam.railways.client.TrackSlopeTransform.create(shape, angle);
                require(Math.abs(rotation.apply(a).distanceTo(rotation.apply(b)) - a.distanceTo(b)) < 0.000001,
                        "track smoothing preserves geometry size");
            }
        }
        var pivot = new net.minecraft.world.phys.Vec3(0, 0.25, 0.5);
        require(com.railwayteam.railways.client.TrackSlopeTransform.create(com.simibubi.create.content.trains.track.TrackShape.XO, 30)
                .apply(pivot).distanceTo(pivot) < 0.000001, "track smoothing pivot remains anchored");
        System.out.println("PORT_CORE PASS: train codec, NBT/UUID/position compatibility, interaction fallback and frozen geometry replay");
    }

    private static void capEquipmentChecks() {
        var assets = java.nio.file.Path.of(System.getProperty("railways.portAssets"));
        int count = 0;
        for (var color : net.minecraft.world.item.DyeColor.values()) {
            var file = assets.resolve("equipment/conductor_cap/" + color.getName() + ".json");
            try (var reader = java.nio.file.Files.newBufferedReader(file)) {
                var equipment = net.minecraft.client.resources.model.EquipmentClientInfo.CODEC.parse(
                        com.mojang.serialization.JsonOps.INSTANCE, com.google.gson.JsonParser.parseReader(reader)).getOrThrow();
                for (var type : java.util.List.of(net.minecraft.client.resources.model.EquipmentClientInfo.LayerType.HUMANOID,
                        net.minecraft.client.resources.model.EquipmentClientInfo.LayerType.HUMANOID_BABY)) {
                    require(equipment.getLayers(type).size() == 1, "cap equipment defines exactly one native texture layer");
                    var texture = equipment.getLayers(type).getFirst().getTextureLocation(type);
                    require(texture.getNamespace().equals("railways") && java.nio.file.Files.isRegularFile(assets.resolve(texture.getPath())),
                            "cap texture resolves through native equipment path");
                }
                count++;
            } catch (java.io.IOException failure) { throw new AssertionError("cap equipment asset missing", failure); }
        }
        require(count == 16, "all dye-coloured caps have equipment assets");
    }

    private static void shapeCodecChecks() {
        var shape = net.minecraft.world.phys.shapes.Shapes.or(
                net.minecraft.world.phys.shapes.Shapes.box(0.125, 0, 0.25, 0.875, 0.5, 0.75),
                net.minecraft.world.phys.shapes.Shapes.box(0.25, 0.5, 0.375, 0.75, 0.875, 0.625));
        var shaper = net.createmod.catnip.api.math.VoxelShaper.forHorizontal(shape, net.minecraft.core.Direction.NORTH)
                .withVerticalShapes(net.minecraft.world.phys.shapes.Shapes.empty());
        var encoded = com.railwayteam.railways.util.VoxelShaperCodec.CODEC.encodeStart(NbtOps.INSTANCE, shaper).getOrThrow();
        var decoded = com.railwayteam.railways.util.VoxelShaperCodec.CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
        for (var direction : net.minecraft.core.Direction.values())
            require(!net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(shaper.get(direction), decoded.get(direction), net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME),
                    "directional shape codec preserves exact occupied geometry");
    }

    private static void quadCropChecks() {
        var origin = new org.joml.Vector3f(0, 0, 0);
        var first = new org.joml.Vector3f(1, 0, 0);
        var second = new org.joml.Vector3f(0, 1, 0);
        var geometry = new com.railwayteam.railways.client.QuadCropGeometry(origin, first, second,
                net.minecraft.client.model.geom.builders.UVPair.pack(0, 0),
                net.minecraft.client.model.geom.builders.UVPair.pack(1, 0), net.minecraft.client.model.geom.builders.UVPair.pack(0, 1));
        var clipped = geometry.crop(origin, 0, new net.minecraft.world.phys.AABB(0.25, 0.125, -1, 0.75, 0.875, 1),
                new net.minecraft.world.phys.Vec3(2, 3, 4));
        require(new org.joml.Vector3f(clipped.position()).distance(2.25F, 3.125F, 4) < 0.00001F, "quad crop moves clamped vertex");
        require(Math.abs(net.minecraft.client.model.geom.builders.UVPair.unpackU(clipped.uv()) - 0.25F) < 0.00001F
                && Math.abs(net.minecraft.client.model.geom.builders.UVPair.unpackV(clipped.uv()) - 0.125F) < 0.00001F,
                "quad crop preserves texture coordinates before translation");
        var rotated = new com.railwayteam.railways.client.QuadCropGeometry(new org.joml.Vector3f(1, 0, 0),
                new org.joml.Vector3f(1, 0, 1), new org.joml.Vector3f(0, 0, 0),
                net.minecraft.client.model.geom.builders.UVPair.pack(0, 0), net.minecraft.client.model.geom.builders.UVPair.pack(1, 0),
                net.minecraft.client.model.geom.builders.UVPair.pack(0, 1));
        var rotatedVertex = rotated.crop(new org.joml.Vector3f(1, 0, 0), 0,
                new net.minecraft.world.phys.AABB(0.25, -1, 0.125, 0.75, 1, 0.875), net.minecraft.world.phys.Vec3.ZERO);
        require(Math.abs(net.minecraft.client.model.geom.builders.UVPair.unpackU(rotatedVertex.uv()) - 0.125F) < 0.00001F
                && Math.abs(net.minecraft.client.model.geom.builders.UVPair.unpackV(rotatedVertex.uv()) - 0.25F) < 0.00001F,
                "quad crop follows rotated texture axes");
        var degenerate = new com.railwayteam.railways.client.QuadCropGeometry(origin, origin, origin, 0, 0, 0);
        long original = net.minecraft.client.model.geom.builders.UVPair.pack(0.3F, 0.7F);
        require(degenerate.crop(first, original, new net.minecraft.world.phys.AABB(0, 0, 0, 1, 1, 1), net.minecraft.world.phys.Vec3.ZERO).uv() == original,
                "degenerate quad retains finite original UV");
    }

    private static void containerFactoryChecks() {
        try {
            var node = new org.objectweb.asm.tree.ClassNode();
            node.version = org.objectweb.asm.Opcodes.V21;
            node.access = org.objectweb.asm.Opcodes.ACC_PUBLIC;
            node.name = "portchecks/generated/ContainerFactory";
            node.superName = "java/lang/Object";
            node.fields.add(new org.objectweb.asm.tree.FieldNode(org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_STATIC, "calls", "I", null, null));
            String descriptor = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/inventory/ContainerLevelAccess;";
            var method = new org.objectweb.asm.tree.MethodNode(org.objectweb.asm.Opcodes.ACC_PUBLIC | org.objectweb.asm.Opcodes.ACC_STATIC, "create", descriptor, null, null);
            method.instructions.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.GETSTATIC, node.name, "calls", "I"));
            method.instructions.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.ICONST_1));
            method.instructions.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.IADD));
            method.instructions.add(new org.objectweb.asm.tree.FieldInsnNode(org.objectweb.asm.Opcodes.PUTSTATIC, node.name, "calls", "I"));
            method.instructions.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.ACONST_NULL));
            method.instructions.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.ARETURN));
            method.maxStack = 2; method.maxLocals = 2;
            node.methods.add(method);
            com.railwayteam.railways.forge.asm.ContainerLevelAccessASM.processNode(node);
            // Preserve the production stack-map frame instead of letting ASM synthesize it.
            var writer = new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            class Loader extends ClassLoader {
                Loader() { super(CorePortChecks.class.getClassLoader()); }
                Class<?> define(byte[] bytes) { return defineClass(null, bytes, 0, bytes.length); }
            }
            var type = new Loader().define(writer.toByteArray());
            var create = type.getMethod("create", net.minecraft.world.level.Level.class, net.minecraft.core.BlockPos.class);
            var fixture = new com.railwayteam.railways.content.moving_bes.GuiBlockLevelAccess();
            com.railwayteam.railways.content.moving_bes.GuiBlockUtils.result = fixture;
            require(create.invoke(null, null, null) == fixture, "moving-container factory returns custom access");
            require(type.getField("calls").getInt(null) == 0, "custom container bypasses original factory");
            com.railwayteam.railways.content.moving_bes.GuiBlockUtils.result = null;
            require(create.invoke(null, null, null) == null, "missing custom container falls through");
            require(type.getField("calls").getInt(null) == 1, "original container factory runs once");
        } catch (ReflectiveOperationException failure) { throw new AssertionError("container factory bytecode verification", failure); }
    }

    private static void bufferTransformChecks() {
        var pose = new com.mojang.blaze3d.vertex.PoseStack();
        var light = new java.util.concurrent.atomic.AtomicInteger();
        var delegate = (net.createmod.catnip.api.client.render.SuperByteBuffer) java.lang.reflect.Proxy.newProxyInstance(
                CorePortChecks.class.getClassLoader(), new Class<?>[] {net.createmod.catnip.api.client.render.SuperByteBuffer.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getTransforms")) return pose;
                    if (method.getName().equals("light")) light.set((Integer) args[0]);
                    return proxy;
                });
        var buffer = new com.railwayteam.railways.client.PortSuperBuffer(delegate);
        buffer.light(123).translate(2, 3, 4).rotateY((float) Math.PI / 2).scale(2);
        var point = pose.last().pose().transformPosition(new org.joml.Vector3f(1, 0, 0));
        require(point.distance(2, 3, 2) < 0.00001F, "buffer preserves fluent transform order and radians");
        require(light.get() == 123, "buffer forwards light to native delegate");
        pose.setIdentity();
        buffer.rotateCentered((float) Math.PI / 3, net.minecraft.core.Direction.EAST);
        var pivot = pose.last().pose().transformPosition(new org.joml.Vector3f(0.5F, 0.5F, 0.5F));
        require(pivot.distance(0.5F, 0.5F, 0.5F) < 0.00001F, "buffer rotation preserves center pivot");
    }

    private static void vertexChecks() {
        var vertices = new com.railwayteam.railways.client.VertexRecorder();
        vertices.addVertex(1.25F, -2F, 3.5F).setColor(64, 32, 16, 128).setUv(0.25F, 0.75F)
                .setUv1(2, 3).setUv2(240, 240).setNormal(0, 0, 1).setLineWidth(2.5F);
        for (int i = 1; i < 66; i++) vertices.addVertex(i, i + 0.5F, -i);
        var replay = vertices.freeze();
        boolean rejected = false;
        try { vertices.addVertex(0, 0, 0); } catch (IllegalStateException expected) { rejected = true; }
        require(rejected, "frozen geometry must reject late writes");
        var output = new VertexSink();
        replay.accept(output);
        require(output.count == 66, "all captured vertices survive buffer growth");
        require(output.values[0][0] == 1.25F && output.values[0][1] == -2F && output.values[0][2] == 3.5F, "captured positions");
        require(output.colors[0] == 0x80402010, "captured color channels and alpha");
        require(output.values[0][3] == 0.25F && output.values[0][4] == 0.75F, "captured texture coordinates");
        require(output.overlays[0] == (3 << 16 | 2) && output.lights[0] == (240 << 16 | 240), "captured overlay and light");
        require(output.values[0][7] == 1F && output.values[0][8] == 2.5F, "captured normals and line width");
        require(output.values[65][0] == 65F && output.colors[65] == -1 && output.values[65][8] == 1F, "vertex growth and default attributes");
        var secondOutput = new VertexSink();
        replay.accept(secondOutput);
        require(secondOutput.count == output.count && secondOutput.colors[0] == output.colors[0], "frozen geometry supports repeatable replay");
    }

    private static final class VertexSink implements com.mojang.blaze3d.vertex.VertexConsumer {
        int count;
        final float[][] values = new float[128][9];
        final int[] colors = new int[128], overlays = new int[128], lights = new int[128];
        @Override public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
            values[count][0] = x; values[count][1] = y; values[count][2] = z; count++; return this;
        }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) { return setColor(a << 24 | r << 16 | g << 8 | b); }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setColor(int color) { colors[count - 1] = color; return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) { values[count - 1][3] = u; values[count - 1][4] = v; return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { overlays[count - 1] = v << 16 | u; return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) { lights[count - 1] = v << 16 | u; return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) { values[count - 1][5] = x; values[count - 1][6] = y; values[count - 1][7] = z; return this; }
        @Override public com.mojang.blaze3d.vertex.VertexConsumer setLineWidth(float width) { values[count - 1][8] = width; return this; }
    }
}
