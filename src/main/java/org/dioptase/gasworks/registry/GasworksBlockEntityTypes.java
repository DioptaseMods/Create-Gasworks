package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlockEntity;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

public class GasworksBlockEntityTypes {

    public static final BlockEntityEntry<GasDuctBlockEntity> INDUSTRIAL_IRON_DUCT = REGISTRATE
            .blockEntity("industrial_iron_duct", GasDuctBlockEntity::new)
            .validBlocks(GasworksBlocks.INDUSTRIAL_IRON_DUCT)
            .register();

    public static void init() {}
}
