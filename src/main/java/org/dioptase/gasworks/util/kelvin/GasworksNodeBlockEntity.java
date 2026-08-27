package org.dioptase.gasworks.util.kelvin;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class GasworksNodeBlockEntity extends SmartBlockEntity {
    //Would not be possible without the amazing work from the clockwork team!
    public GasworksNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (this.level.isClientSide) return;
        // if (this.dataToLoad) {}
    }
}
