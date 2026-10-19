package org.dioptase.gasworks.content.logistics.gas.canister;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.util.celsius.GasworksNodeBlockEntity;

public class GasCanisterBlockEntity extends GasworksNodeBlockEntity {
    public GasCanisterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
