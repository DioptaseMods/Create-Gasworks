package org.dioptase.gasworks.registry;

import org.dioptase.gasworks.Gasworks;
import org.valkyrienskies.kelvin.api.GasType;
import org.valkyrienskies.kelvin.impl.registry.GasTypeRegistry;

public class GasworksGases {
    public static final GasType OXYGEN = new GasType(
            "Oxygen",
            Gasworks.asResource("oxygen"),
            1.15,
            0.88e-5,  // dynamic viscosity, kg/(m*s)
            14.30,    // specific heat capacity, J/(K*g)
            0.18,     // thermal conductivity, W/(m*K)
            72.0,     // Sutherland constant
            1.4,      // adiabatic index
            GasType.Companion.getPLACEHOLDER_ICON());

    public static void init() {
        GasTypeRegistry.INSTANCE.registerGasType(OXYGEN);
    }
}
