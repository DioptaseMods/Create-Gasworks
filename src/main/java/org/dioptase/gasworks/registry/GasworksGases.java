package org.dioptase.gasworks.registry;

import org.dioptase.gasworks.Gasworks;
import org.valkyrienskies.kelvin.api.GasType;
import org.valkyrienskies.kelvin.impl.registry.GasTypeRegistry;

public class GasworksGases {
    public static final GasType OXYGEN = new GasType(
            "Oxygen",
            Gasworks.asResource("oxygen"),
            1.429,   // Density at STP, g/L (kg/m^3)
            1.92e-5, // dynamic viscosity at STP, kg/(m*s)
            0.918,   // specific heat capacity, J/(K*g)
            0.026,   // thermal conductivity, W/(m*K)
            127.0,   // Sutherland constant, K
            1.4,     // adiabatic index
            Gasworks.asResource("textures/gas/oxygen.png")
    );

    public static void init() {
        GasTypeRegistry.INSTANCE.registerGasType(OXYGEN);
    }
}
