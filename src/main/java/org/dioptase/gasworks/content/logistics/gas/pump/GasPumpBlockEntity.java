package org.dioptase.gasworks.content.logistics.gas.pump;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.foundation.util.celsius.GasworksKineticNodeBlockEntity;

public class GasPumpBlockEntity extends GasworksKineticNodeBlockEntity {
    public GasPumpBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }
}
