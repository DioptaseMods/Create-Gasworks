package org.dioptase.gasworks.content.logistics.gas.duct;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum DuctTier implements StringRepresentable {

    COPPER("copper", 11100000.0, 1357.7, 401.0, 385.0),
    INDUSTRIAL_IRON("industrial_iron", 16375049.0, 1811.0, 80.0, 449.0), //dunno if the heat cap values are correct, FYI!
    STEEL("steel", 16375049.0, 1811.0, 80.0, 449.0);

    public static final Codec<DuctTier> CODEC = StringRepresentable.fromEnum(DuctTier::values);

    private final String name;
    public final double maxPressure;
    public final double maxTemperature;
    public final double heatConductivity;
    public final double heatCapacity;

    /**
     * @param name serialized name
     * @param maxPressure Pa
     * @param maxTemperature K
     * @param heatConductivity W/(m·K)
     * @param heatCapacity J/(kg·K)
     */
    DuctTier(String name, double maxPressure, double maxTemperature, double heatConductivity, double heatCapacity) {
        this.name = name;
        this.maxPressure = maxPressure;
        this.maxTemperature = maxTemperature;
        this.heatConductivity = heatConductivity;
        this.heatCapacity = heatCapacity;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
