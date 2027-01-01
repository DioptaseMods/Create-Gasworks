package org.dioptase.gasworks.content.logistics.gas.pump;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GasPumpBlock extends DirectionalKineticBlock implements IBE<GasPumpBlockEntity>, IFluidVesselBlock, ICogWheel {
    public GasPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return null;
    }

    @Override
    public Class<GasPumpBlockEntity> getBlockEntityClass() {
        return GasPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasPumpBlockEntity> getBlockEntityType() {
        return null;
    }

    @Override
    public float getVolumeLitres() {
        return 1000.0f;
    }

    @Override
    public boolean merges() {
        return false;
    }

    @Override
    public float getConductance() {
        return 0;
    }

    @Override
    public float getNominalBurstPressure() {
        return 0;
    }

    @Override
    public float boost(Level level, BlockPos pos, BlockState state) {
        return IFluidVesselBlock.super.boost(level, pos, state);
    }
}
