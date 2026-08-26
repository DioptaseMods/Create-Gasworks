package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksBlocks {

    public static BlockEntry<Block> CARBON_BRICKS = REGISTRATE.block("carbon_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .properties(p -> p.sound(SoundType.POLISHED_DEEPSLATE)
                    .mapColor(MapColor.COLOR_GRAY))
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static BlockEntry<Block> FIRE_BRICKS = REGISTRATE.block("fire_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .properties(p -> p.sound(SoundType.ANCIENT_DEBRIS)
                    .mapColor(MapColor.TERRACOTTA_GRAY))
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static void init() {}
}
