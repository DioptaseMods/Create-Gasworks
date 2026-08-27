package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.valkyrienskies.kelvin.util.INodeBlock;

public class GasCanisterBlock extends Block implements IBE<GasCanisterBlockEntity>, INodeBlock {
    public GasCanisterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<GasCanisterBlockEntity> getBlockEntityClass() {
        return null;
    }

    @Override
    public BlockEntityType<? extends GasCanisterBlockEntity> getBlockEntityType() {
        return null;
    }
}
