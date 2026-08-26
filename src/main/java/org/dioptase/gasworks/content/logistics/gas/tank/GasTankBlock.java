package org.dioptase.gasworks.content.logistics.gas.tank;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.valkyrienskies.kelvin.util.INodeBlock;

public class GasTankBlock extends Block implements INodeBlock, IBE<GasTankBlockEntity> {
    public GasTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<GasTankBlockEntity> getBlockEntityClass() {
        return null;
    }

    @Override
    public BlockEntityType<? extends GasTankBlockEntity> getBlockEntityType() {
        return null;
    }
}
