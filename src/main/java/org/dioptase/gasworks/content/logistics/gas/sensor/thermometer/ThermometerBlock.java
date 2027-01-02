package org.dioptase.gasworks.content.logistics.gas.sensor.thermometer;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Helper.SensorReadings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.dioptase.gasworks.content.logistics.gas.sensor.SensorBlock;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;
import org.jetbrains.annotations.NotNull;

public class ThermometerBlock extends SensorBlock implements IBE<ThermometerBlockEntity> {
    public static final MapCodec<ThermometerBlock> CODEC = simpleCodec(ThermometerBlock::new);

    public ThermometerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public double readAt(ServerLevel level, BlockPos pos) {
        return SensorReadings.temperature(level, pos);
    }

    @Override
    public double getDialMin() {
        return -50;
    }

    @Override
    public double getDialMax() {
        return 200;
    }

    @Override
    public Class<ThermometerBlockEntity> getBlockEntityClass() {
        return ThermometerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ThermometerBlockEntity> getBlockEntityType() {
        return GasworksBlockEntityTypes.THERMOMETER.get();
    }

    @Override
    protected @NotNull MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
