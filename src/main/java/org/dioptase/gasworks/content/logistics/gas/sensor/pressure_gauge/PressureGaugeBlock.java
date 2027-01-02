package org.dioptase.gasworks.content.logistics.gas.sensor.pressure_gauge;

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

public class PressureGaugeBlock extends SensorBlock implements IBE<PressureGaugeBlockEntity> {
    public static final MapCodec<PressureGaugeBlock> CODEC = simpleCodec(PressureGaugeBlock::new);

    public PressureGaugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public double readAt(ServerLevel level, BlockPos pos) {
        return SensorReadings.pressure(level, pos);
    }

    @Override
    public double getDialMin() {
        return 0;
    }

    @Override
    public double getDialMax() {
        return 50;
    }

    @Override
    public Class<PressureGaugeBlockEntity> getBlockEntityClass() {
        return PressureGaugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PressureGaugeBlockEntity> getBlockEntityType() {
        return GasworksBlockEntityTypes.PRESSURE_GAUGE.get();
    }

    @Override
    protected @NotNull MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }
}
