package org.dioptase.gasworks.registry;

import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.Direction;
import org.dioptase.gasworks.Gasworks;

import java.util.EnumMap;
import java.util.Map;

public class GasworksPartialModels {

    public static final PartialModel GAS_DUCT_CASING = block("industrial_iron_duct/casing");

    public static final Map<ComponentPartials, Map<Direction, PartialModel>> GAS_DUCT_ATTACHMENTS =
            new EnumMap<>(ComponentPartials.class);

    static {
        for (ComponentPartials type : ComponentPartials.values()) {
            Map<Direction, PartialModel> map = new EnumMap<>(Direction.class);
            for (Direction d : Iterate.directions) {
                String asId = Lang.asId(type.name());
                map.put(d, block("industrial_iron_duct/" + asId + "/" + Lang.asId(d.getSerializedName())));
            }
            GAS_DUCT_ATTACHMENTS.put(type, map);
        }
    }

    private static PartialModel block(String path) {
        return PartialModel.of(Gasworks.asResource("block/" + path));
    }

    public static void init() {
        // init classloader
    }
}
