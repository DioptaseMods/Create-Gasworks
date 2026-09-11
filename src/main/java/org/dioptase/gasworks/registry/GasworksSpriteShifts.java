package org.dioptase.gasworks.registry;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import net.createmod.catnip.data.Couple;
import org.dioptase.gasworks.Gasworks;

public class GasworksSpriteShifts {

    public static final Couple<CTSpriteShiftEntry> GAS_TANK_TOP = tank("top"), GAS_TANK_FRONT = tank("front"),
            GAS_TANK_SIDE = tank("side"), GAS_TANK_BOTTOM = tank("bottom");

    private static Couple<CTSpriteShiftEntry> tank(String name) {
        final String prefixed = "block/gas_tank/gas_tank_" + name;
        return Couple.createWithContext(
                medium -> CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, Gasworks.asResource(prefixed + "_small"),
                        Gasworks.asResource(medium ? prefixed + "_medium" : prefixed + "_large")));
    }

    public static void init() {}
}
