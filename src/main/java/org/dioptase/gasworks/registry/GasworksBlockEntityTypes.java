package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import org.dioptase.gasworks.content.logistics.gas.canister.GasCanisterBlockEntity;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlockEntity;
import org.dioptase.gasworks.content.logistics.gas.sensor.SensorRenderer;
import org.dioptase.gasworks.content.logistics.gas.sensor.pressure_gauge.PressureGaugeBlockEntity;
import org.dioptase.gasworks.content.logistics.gas.sensor.thermometer.ThermometerBlockEntity;
import org.dioptase.gasworks.content.logistics.gas.tank.GasTankBlockEntity;

import java.util.Arrays;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

public class GasworksBlockEntityTypes {

    public static final BlockEntityEntry<GasDuctBlockEntity> GAS_DUCT = REGISTRATE
            .blockEntity("gas_duct", GasDuctBlockEntity::new)
            .validBlocks(
                    GasworksBlocks.INDUSTRIAL_IRON_DUCT,
                    GasworksBlocks.COPPER_DUCT
            )
            .register();

    public static final BlockEntityEntry<GasTankBlockEntity> GAS_TANK = REGISTRATE
            .blockEntity("gas_tank", GasTankBlockEntity::new)
            .validBlocks(
                    GasworksBlocks.GAS_TANK
            )
            .register();

    public static final BlockEntityEntry<GasCanisterBlockEntity> GAS_CANISTER = REGISTRATE
            .blockEntity("gas_canister", GasCanisterBlockEntity::new)
            .validBlock(GasworksBlocks.GAS_CANISTER)
            .register();

    public static final BlockEntityEntry<ThermometerBlockEntity> THERMOMETER = REGISTRATE
            .blockEntity("thermometer", ThermometerBlockEntity::new)
            .validBlock(GasworksBlocks.THERMOMETER)
            .renderer(() -> SensorRenderer::new)
            .register();

    public static final BlockEntityEntry<PressureGaugeBlockEntity> PRESSURE_GAUGE = REGISTRATE
            .blockEntity("pressure_gauge", PressureGaugeBlockEntity::new)
            .validBlock(GasworksBlocks.PRESSURE_GAUGE)
            .renderer(() -> SensorRenderer::new)
            .register();

    public static void init() {}
}
