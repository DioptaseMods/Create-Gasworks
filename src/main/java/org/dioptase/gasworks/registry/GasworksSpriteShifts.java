package org.dioptase.gasworks.registry;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import org.dioptase.gasworks.Gasworks;

public class GasworksSpriteShifts {

    public static final CTSpriteShiftEntry GAS_TANK = CTSpriteShifter.getCT(
            AllCTTypes.RECTANGLE,
            Gasworks.asResource("block/gas_tank_single"),
            Gasworks.asResource("block/gas_tank_connected")
    );

    public static void init() {}
}
