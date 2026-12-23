package org.dioptase.gasworks.registry;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;
import net.createmod.catnip.data.Couple;
import net.minecraft.resources.ResourceLocation;
import org.dioptase.gasworks.Gasworks;

public class GasworksSpriteShifts {

    public static final CTSpriteShiftEntry INDUSTRIAL_CASING = omni("industrial_casing");

    public static final CTSpriteShiftEntry HEAT_PIPES = getCT(AllCTTypes.RECTANGLE, "heat_pipes");

    public static final Couple<CTSpriteShiftEntry> GAS_TANK_TOP = tank("top"), GAS_TANK_FRONT = tank("front"),
            GAS_TANK_SIDE = tank("side"), GAS_TANK_BOTTOM = tank("bottom");

    private static Couple<CTSpriteShiftEntry> tank(String name) {
        final String prefixed = "block/gas_tank/gas_tank_" + name;
        return Couple.createWithContext(
                medium -> CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, Gasworks.asResource(prefixed + "_small"),
                        Gasworks.asResource(medium ? prefixed + "_medium" : prefixed + "_large")));
    }

    private static CTSpriteShiftEntry omni(String name) {
        return getCT(AllCTTypes.OMNIDIRECTIONAL, name);
    }

    private static CTSpriteShiftEntry horizontal(String name) {
        return getCT(AllCTTypes.HORIZONTAL, name);
    }

    private static CTSpriteShiftEntry vertical(String name) {
        return getCT(AllCTTypes.VERTICAL, name);
    }

    private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName, String connectedTextureName) {
        return com.simibubi.create.foundation.block.connected.CTSpriteShifter.getCT(type,
                ResourceLocation.fromNamespaceAndPath(Gasworks.MOD_ID, "block/" + blockTextureName),
                ResourceLocation.fromNamespaceAndPath(Gasworks.MOD_ID, "block/" + connectedTextureName + "_connected"));
    }

    private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName) {
        return getCT(type, blockTextureName, blockTextureName);
    }

    public static void init() {}
}
