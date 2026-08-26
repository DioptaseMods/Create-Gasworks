package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import org.dioptase.gasworks.content.logistics.gas.pipe.GasDuctBlockEntity;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

public class GasworksBlockEntityTypes {

    public static final BlockEntityEntry<GasDuctBlockEntity> GAS_DUCT = REGISTRATE
            .blockEntity("gas_duct", GasDuctBlockEntity::new)
            .validBlocks(GasworksBlocks.GAS_DUCT)
            .register();

    public static void init() {}
}
