package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksBlocks {

    public static BlockEntry<Block> CARBON_BRICKS = REGISTRATE.block("carbon_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static BlockEntry<Block> FIRE_BRICKS = REGISTRATE.block("fire_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static void init() {}
}
