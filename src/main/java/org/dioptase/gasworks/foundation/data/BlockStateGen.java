package org.dioptase.gasworks.foundation.data;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.simibubi.create.Create;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.Pointing;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import org.apache.commons.lang3.tuple.Pair;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlock;
import org.dioptase.gasworks.content.logistics.gas.sensor.SensorBlock;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class BlockStateGen {
    public static <P extends GasDuctBlock> NonNullBiConsumer<DataGenContext<Block, P>, RegistrateBlockstateProvider> duct(ResourceLocation particle) {
        return (c, p) -> {
            String path = "block/" + c.getName();
            Gasworks.LOGGER.info(c.getName());

            String LU = "lu";
            String RU = "ru";
            String LD = "ld";
            String RD = "rd";
            String LR = "lr";
            String UD = "ud";
            String U = "u";
            String D = "d";
            String L = "l";
            String R = "r";

            List<String> orientations = ImmutableList.of(LU, RU, LD, RD, LR, UD, U, D, L, R);

            Map<String, Pair<Integer, Integer>> uvs = ImmutableMap.<String, Pair<Integer, Integer>>builder()
                    .put(LU, Pair.of(12, 4))
                    .put(RU, Pair.of(8, 4))
                    .put(LD, Pair.of(12, 0))
                    .put(RD, Pair.of(8, 0))
                    .put(LR, Pair.of(4, 8))
                    .put(UD, Pair.of(0, 8))
                    .put(U, Pair.of(4, 4))
                    .put(D, Pair.of(0, 0))
                    .put(L, Pair.of(4, 0))
                    .put(R, Pair.of(0, 4))
                    .build();

            Map<Axis, ResourceLocation> coreTemplates = new IdentityHashMap<>();
            Map<Pair<String, Axis>, ModelFile> coreModels = new HashMap<>();

            for (Axis axis : Iterate.axes)
                coreTemplates.put(axis, p.modLoc(path + "/core_" + axis.getSerializedName()));

            // Span of each tile in 0-16 UV space: (10 / 40) * 16 = 4.0F
            float uvSpan = 4.0F;

            for (Axis axis : Iterate.axes) {
                ResourceLocation parent = coreTemplates.get(axis);
                for (String s : orientations) {
                    Pair<String, Axis> key = Pair.of(s, axis);
                    String modelName = path + "/" + s + "_" + axis.getSerializedName();
                    coreModels.put(key, p.models()
                            .withExistingParent(modelName, parent)
                            .texture("0", p.modLoc("block/" + c.getName() + "_connected"))
                            .texture("1", p.modLoc("block/" + c.getName() + "_connected"))
                            .texture("particle", particle)
                            .element()
                            // 10-pixel pipe bounds: centered from 3 to 13
                            .from(3, 3, 3)
                            .to(13, 13, 13)
                            .face(Direction.get(Direction.AxisDirection.POSITIVE, axis))
                            .end()
                            .face(Direction.get(Direction.AxisDirection.NEGATIVE, axis))
                            .end()
                            .faces((d, builder) -> {
                                Pair<Integer, Integer> pair = uvs.get(s);
                                float u = pair.getKey();
                                float v = pair.getValue();

                                if (d == Direction.UP)
                                    builder.uvs(u + uvSpan, v + uvSpan, u, v);
                                if (d == Direction.DOWN)
                                    builder.uvs(u + uvSpan, v, u, v + uvSpan);
                                if (d == Direction.NORTH)
                                    builder.uvs(u, v, u + uvSpan, v + uvSpan);
                                if (d == Direction.SOUTH)
                                    builder.uvs(u + uvSpan, v, u, v + uvSpan);
                                if (d == Direction.EAST)
                                    builder.uvs(u, v, u + uvSpan, v + uvSpan);
                                if (d == Direction.WEST)
                                    builder.uvs(u + uvSpan, v, u, v + uvSpan);
                                builder.texture("#0");
                            })
                            .end());
                }
            }

            MultiPartBlockStateBuilder builder = p.getMultipartBuilder(c.get());
            for (Axis axis : Iterate.axes) {
                putPart(coreModels, builder, axis, LU, true, false, true, false);
                putPart(coreModels, builder, axis, RU, true, false, false, true);
                putPart(coreModels, builder, axis, LD, false, true, true, false);
                putPart(coreModels, builder, axis, RD, false, true, false, true);
                putPart(coreModels, builder, axis, UD, true, true, false, false);
                putPart(coreModels, builder, axis, U, true, false, false, false);
                putPart(coreModels, builder, axis, D, false, true, false, false);
                putPart(coreModels, builder, axis, LR, false, false, true, true);
                putPart(coreModels, builder, axis, L, false, false, true, false);
                putPart(coreModels, builder, axis, R, false, false, false, true);
            }
        };
    }

    private static void putPart(Map<Pair<String, Axis>, ModelFile> coreModels, MultiPartBlockStateBuilder builder,
                                Axis axis, String s, boolean up, boolean down, boolean left, boolean right) {
        Direction positiveAxis = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        Map<Direction, BooleanProperty> propertyMap = PipeBlock.PROPERTY_BY_DIRECTION;

        Direction upD = Pointing.UP.getCombinedDirection(positiveAxis);
        Direction leftD = Pointing.LEFT.getCombinedDirection(positiveAxis);
        Direction rightD = Pointing.RIGHT.getCombinedDirection(positiveAxis);
        Direction downD = Pointing.DOWN.getCombinedDirection(positiveAxis);

        if (axis == Axis.Y || axis == Axis.X) {
            leftD = leftD.getOpposite();
            rightD = rightD.getOpposite();
        }

        builder.part()
                .modelFile(coreModels.get(Pair.of(s, axis)))
                .addModel()
                .condition(propertyMap.get(upD), up)
                .condition(propertyMap.get(leftD), left)
                .condition(propertyMap.get(rightD), right)
                .condition(propertyMap.get(downD), down)
                .end();
    }

    public static ModelFile.ExistingModelFile modModel(RegistrateBlockstateProvider prov, String name) {
        return prov.models().getExistingFile(prov.modLoc(name));
    }

    public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> northFacing(String name) {
        return (ctx, prov) -> prov.getVariantBuilder(ctx.getEntry()).forAllStates(state -> {
            var builder = ConfiguredModel.builder();
            builder.modelFile(modModel(prov, name));
            switch (state.getValue(SensorBlock.FACE)) {
                case FLOOR -> builder.rotationX(90);
                case CEILING -> builder.rotationX(270);
                case WALL -> {
                    switch (state.getValue(SensorBlock.FACING)) {
                        case NORTH -> builder.rotationY(180);
                        case EAST -> builder.rotationY(270);
                        case WEST -> builder.rotationY(90);
                    }
                }
            }
            return builder.build();
        });
    }
}
