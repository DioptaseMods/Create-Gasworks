package org.dioptase.gasworks.registry;

import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctAttachmentModel;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlock;
import org.dioptase.gasworks.foundation.data.BlockStateGen;

import static com.simibubi.create.foundation.data.CreateRegistrate.casingConnectivity;
import static com.simibubi.create.foundation.data.CreateRegistrate.connectedTextures;
import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksBlocks {

    public static final BlockEntry<Block> CARBON_BRICKS = REGISTRATE.block("carbon_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .properties(p -> p.sound(SoundType.POLISHED_DEEPSLATE)
                    .mapColor(MapColor.COLOR_GRAY))
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static final BlockEntry<Block> FIRE_BRICKS = REGISTRATE.block("fire_bricks", Block::new)
            .initialProperties(() -> Blocks.BRICKS)
            .properties(p -> p.sound(SoundType.ANCIENT_DEBRIS)
                    .mapColor(MapColor.TERRACOTTA_GRAY))
            .transform(pickaxeOnly())
            .simpleItem()
            .register();

    public static final BlockEntry<CasingBlock> STEEL_CASING = REGISTRATE.block("steel_casing", CasingBlock::new)
            .initialProperties(SharedProperties::netheriteMetal)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY))
            .transform(pickaxeOnly())
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(GasworksPartialModels.STEEL_CASING)))
            .onRegister(casingConnectivity((block, cc) -> cc.makeCasing(block, GasworksPartialModels.STEEL_CASING)))
            .simpleItem()
            .register();

    public static final BlockEntry<GasDuctBlock> INDUSTRIAL_IRON_DUCT = REGISTRATE.block("industrial_iron_duct", GasDuctBlock::industrialIron)
            .initialProperties(SharedProperties::netheriteMetal)
            .properties(p -> p.forceSolidOff())
            .transform(pickaxeOnly())
            .blockstate(BlockStateGen.duct(Create.asResource("block/industrial_iron_block_top")))
            .onRegister(CreateRegistrate.blockModel(() -> GasDuctAttachmentModel::withAO))
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<GasDuctBlock> COPPER_DUCT = REGISTRATE.block("copper_duct", GasDuctBlock::copper)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.forceSolidOff())
            .transform(pickaxeOnly())
            .blockstate(BlockStateGen.duct(ResourceLocation.withDefaultNamespace("block/copper_block")))
            .onRegister(CreateRegistrate.blockModel(() -> GasDuctAttachmentModel::withAO))
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<GasDuctBlock> STEEL_DUCT = REGISTRATE.block("steel_duct", GasDuctBlock::steel)
            .initialProperties(SharedProperties::netheriteMetal)
            .properties(p -> p.forceSolidOff())
            .transform(pickaxeOnly())
            .blockstate(BlockStateGen.duct(Create.asResource("block/industrial_iron_block_top")))
            .onRegister(CreateRegistrate.blockModel(() -> GasDuctAttachmentModel::withAO))
            .item()
            .transform(customItemModel())
            .register();
    public static void init() {}
}
