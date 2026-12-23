package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.util.celsius.GasworksVesselNodes;

public class GasCanisterBlock extends Block implements IBE<GasCanisterBlockEntity>, IFluidVesselBlock {
    public GasCanisterBlock(Properties properties) {
        super(properties);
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
        return 1.0f;
    }

    @Override
    public float getNominalBurstPressure() {
        return 16375049.0f;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            GasworksVesselNodes.onRemoved(level, pos, state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<GasCanisterBlockEntity> getBlockEntityClass() {
        return GasCanisterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasCanisterBlockEntity> getBlockEntityType() {
        return null;
    }
}
