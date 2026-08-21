package org.dioptase.gasworks;

import com.simibubi.create.foundation.data.CreateRegistrate;

public class GasworksRegistrate extends CreateRegistrate {
    protected GasworksRegistrate(String modid) {
        super(modid);
    }

    public static GasworksRegistrate create(String modid) {
        return new GasworksRegistrate(modid);
    }
}
