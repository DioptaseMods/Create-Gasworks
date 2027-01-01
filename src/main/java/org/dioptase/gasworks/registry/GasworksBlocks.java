package org.dioptase.gasworks.registry;

import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.decoration.palettes.ConnectedPillarBlock;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import cute.ame.celsius.Fluid.Registry.FluidComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import org.dioptase.gasworks.content.logistics.gas.canister.GasCanisterBlock;
import org.dioptase.gasworks.content.logistics.gas.canister.GasCanisterItem;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctAttachmentModel;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlock;
import org.dioptase.gasworks.content.logistics.gas.tank.GasTankBlock;
import org.dioptase.gasworks.content.logistics.gas.tank.GasTankCTBehaviour;
import org.dioptase.gasworks.content.logistics.gas.tank.GasTankItem;
import org.dioptase.gasworks.foundation.data.BlockStateGen;

import static com.simibubi.create.api.contraption.storage.item.MountedItemStorageType.mountedItemStorage;
import static com.simibubi.create.foundation.data.CreateRegistrate.casingConnectivity;
import static com.simibubi.create.foundation.data.CreateRegistrate.connectedTextures;
import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static org.dioptase.gasworks.Gasworks.REGISTRATE;

@SuppressWarnings("unused")
public class GasworksBlocks {
    public static final BlockEntry<GasTankBlock> GAS_TANK = REGISTRATE.block("gas_tank", GasTankBlock::new)
            .initialProperties(SharedProperties::netheriteMetal)
            .properties(p -> p
                    .explosionResistance(1200))
            .transform(pickaxeOnly())
            .blockstate((c, p) -> p.getVariantBuilder(c.get())
                    .forAllStatesExcept(s -> ConfiguredModel.builder()
                            .modelFile(AssetLookup.standardModel(c, p))
                            .rotationY(s.getValue(GasTankBlock.HORIZONTAL_AXIS) == Direction.Axis.X ? 90 : 0)
                            .build(), GasTankBlock.NORTH, GasTankBlock.EAST, GasTankBlock.SOUTH, GasTankBlock.WEST, GasTankBlock.UP, GasTankBlock.DOWN))
            .onRegister(connectedTextures(GasTankCTBehaviour::new))
            .transform(mountedItemStorage(AllMountedStorageTypes.VAULT))
            .item(GasTankItem::new)
            .build()
            .register();

    public static final BlockEntry<CasingBlock> INDUSTRIAL_CASING = REGISTRATE.block("industrial_casing", CasingBlock::new)
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.getEntry()))
            .initialProperties(SharedProperties::softMetal)
            .transform(pickaxeOnly())
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(GasworksSpriteShifts.INDUSTRIAL_CASING)))
            .onRegister(casingConnectivity((block, cc) -> cc.makeCasing(block, GasworksSpriteShifts.INDUSTRIAL_CASING)))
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

    public static final BlockEntry<RotatedPillarBlock> LARGE_TURBINE_CASING = REGISTRATE.block("large_turbine_casing", RotatedPillarBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.noOcclusion())
            .transform(pickaxeOnly())
            .blockstate((c, p) -> com.simibubi.create.foundation.data.BlockStateGen.axisBlock(c, p,
                    s -> p.models().getExistingFile(p.modLoc("block/large_turbine_blades/block"))))
            .item()
            .model((c, p) -> p.withExistingParent(c.getName(), p.modLoc("block/large_turbine_blades/item")))
            .build()
            .register();

    public static final BlockEntry<RotatedPillarBlock> TURBINE_CASING = REGISTRATE.block("turbine_casing", RotatedPillarBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.noOcclusion())
            .transform(pickaxeOnly())
            .blockstate((c, p) -> com.simibubi.create.foundation.data.BlockStateGen.axisBlock(c, p,
                    s -> p.models().getExistingFile(p.modLoc("block/turbine_blades/block"))))
            .item()
            .model((c, p) -> p.withExistingParent(c.getName(), p.modLoc("block/turbine_blades/item")))
            .build()
            .register();

    public static final BlockEntry<ConnectedPillarBlock> HEAT_PIPES = REGISTRATE.block("heat_pipes", ConnectedPillarBlock::new)
            .initialProperties(SharedProperties::copperMetal)
            .transform(pickaxeOnly())
            .onRegister(connectedTextures(() -> new RotatedPillarCTBehaviour(GasworksSpriteShifts.HEAT_PIPES, null)))
            .simpleItem()
            .register();

    public static final BlockEntry<GasCanisterBlock> GAS_CANISTER = REGISTRATE.block("gas_canister", GasCanisterBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p.noOcclusion().forceSolidOff())
            .transform(pickaxeOnly())
            .blockstate((c,p) -> com.simibubi.create.foundation.data.BlockStateGen.simpleBlock(c, p, s -> p.models().getExistingFile(p.modLoc("block/" + c.getName()))))

            .loot((lt, block) -> lt.add(block, lt.createSingleItemTable(block)
                    .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY).include(FluidComponents.GAS_CONTENT.get()).include(DataComponents.DYED_COLOR))
            ))
            .item(GasCanisterItem::new)
            .tag(GasworksTags.GAS_CANISTERS, ItemTags.DYEABLE)
            .properties(p -> p.stacksTo(16))
            .build()
            .register();

    //@SuppressWarnings("unchecked")
    //public static final BlockEntry<GasCanisterBlock>[] DYED_GAS_CANISTERS = new BlockEntry[DyeColor.values().length];

    //static {
    //    for (DyeColor color: DyeColor.values()) {
    //        DYED_GAS_CANISTERS[color.ordinal()] = REGISTRATE.block(color.getSerializedName() + "_gas_canister", GasCanisterBlock::new)
    //                .initialProperties(SharedProperties::softMetal)
    //                .properties(p -> p.noOcclusion().forceSolidOff())
    //                .transform(pickaxeOnly())
    //                .blockstate((c,p) -> com.simibubi.create.foundation.data.BlockStateGen.simpleBlock(c, p, s -> p.models().getExistingFile(p.modLoc("block/gas_canisters/" + c.getName()))))
    //                .loot((lt, block) -> lt.add(block, lt.createSingleItemTable(block)
    //                        .apply(CopyComponentsFunction.copyComponents(
    //                                        CopyComponentsFunction.Source.BLOCK_ENTITY)
    //                                .include(FluidComponents.GAS_CONTENT.get()))
    //                ))
    //                .item(GasCanisterItem::new)
    //                .tag(GasworksTags.GAS_CANISTERS)
    //                .model((c,p) ->
    //                        p.withExistingParent(c.getName(), p.modLoc("block/gas_canisters/" + c.getName())))
    //                .properties(p -> p.stacksTo(16))
    //                .build()
    //                .register();
    //    }
    //}

    public static void init() {}
}
