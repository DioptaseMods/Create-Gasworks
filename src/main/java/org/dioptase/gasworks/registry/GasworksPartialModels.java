package org.dioptase.gasworks.registry;

import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.content.logistics.gas.duct.DuctTier;

import java.util.EnumMap;
import java.util.Map;

public class GasworksPartialModels {

    public static final Map<DuctTier, PartialModel> GAS_DUCT_CASINGS =
            new EnumMap<>(DuctTier.class);

    public static final Map<DuctTier, Map<ComponentPartials, Map<Direction, PartialModel>>> GAS_DUCT_ATTACHMENTS =
            new EnumMap<>(DuctTier.class);

    public static final CTSpriteShiftEntry STEEL_CASING = omni("steel_casing");

    static {
        for (DuctTier tier : DuctTier.values()) {
            String prefix = tier.getSerializedName() + "_duct";
            GAS_DUCT_CASINGS.put(tier, block(prefix + "/casing"));

            Map<ComponentPartials, Map<Direction, PartialModel>> tierMap = new EnumMap<>(ComponentPartials.class);
            for (ComponentPartials type : ComponentPartials.values()) {
                Map<Direction, PartialModel> map = new EnumMap<>(Direction.class);
                for (Direction d : Iterate.directions) {
                    String asId = Lang.asId(type.name());
                    map.put(d, block(prefix + "/" + asId + "/" + Lang.asId(d.getSerializedName())));
                }
                tierMap.put(type, map);
            }
            GAS_DUCT_ATTACHMENTS.put(tier, tierMap);
        }
    }

    private static PartialModel block(String path) {
        return PartialModel.of(Gasworks.asResource("block/" + path));
    }

    private static CTSpriteShiftEntry omni(String name) {
        return getCT(AllCTTypes.OMNIDIRECTIONAL, name);
    }

    private static CTSpriteShiftEntry horizontal(String name) {
        return getCT(AllCTTypes.HORIZONTAL, name);
    }

    private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName, String connectedTextureName) {
        return com.simibubi.create.foundation.block.connected.CTSpriteShifter.getCT(type,
                ResourceLocation.fromNamespaceAndPath(Gasworks.MOD_ID, "block/" + blockTextureName),
                ResourceLocation.fromNamespaceAndPath(Gasworks.MOD_ID, "block/" + connectedTextureName + "_connected"));
    }

    private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName) {
        return getCT(type, blockTextureName, blockTextureName);
    }

    public static void init() {
        // init classloader
    }
}
