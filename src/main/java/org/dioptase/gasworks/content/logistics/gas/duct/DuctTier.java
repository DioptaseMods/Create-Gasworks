package org.dioptase.gasworks.content.logistics.gas.duct;

import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.api.NodeBehaviorType;
import org.valkyrienskies.kelvin.api.nodes.PipeDuctNode;

public enum DuctTier {
    INDUSTRIAL_IRON(16375049.0, 1811.0, 80.0, 449.0);

    public final double maxPressure;
    public final double maxTemperature;
    public final double heatConductivity;
    public final double heatCapacity;

    /**
     * @param maxPressure Pa
     * @param maxTemperature K
     * @param heatConductivity W/(m·K)
     * @param heatCapacity J/(kg·K)
     */
    DuctTier(double maxPressure, double maxTemperature, double heatConductivity, double heatCapacity) {
        this.maxPressure = maxPressure;
        this.maxTemperature = maxTemperature;
        this.heatConductivity = heatConductivity;
        this.heatCapacity = heatCapacity;
    }

    public PipeDuctNode createPipeNode(@NotNull DuctNodePos pos, double volume) {
        return new PipeDuctNode(pos, NodeBehaviorType.PIPE, volume, maxPressure, maxTemperature, heatConductivity, heatCapacity);
    }
}
