package org.dioptase.gasworks.content.logistics.gas.canister;

import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Helper.VesselNodes;
import cute.ame.celsius.Fluid.Registry.FluidComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.util.celsius.GasworksNodeBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import cute.ame.celsius.Fluid.Data.SimpleGasContent;

public class GasCanisterBlockEntity extends GasworksNodeBlockEntity {
    @Nullable
    private SimpleGasContent held = null;

    public GasCanisterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable SimpleGasContent heldGas() {
        return this.held;
    }

    @Override
    public void holdGas(@Nullable SimpleGasContent gas) {
        this.held = gas;
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentInput input) {
        super.applyImplicitComponents(input);
        if (!keepsGas())
            return;

        held = input.get(FluidComponents.GAS_CONTENT.get());
    }

    @Override
    protected void collectImplicitComponents(@NotNull DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!keepsGas())
            return;

        SimpleGasContent gas = held;
        if (gas == null && level instanceof ServerLevel serverLevel)
            gas = VesselNodes.share(serverLevel, this);
        if (gas != null && !gas.isEmpty())
            components.set(FluidComponents.GAS_CONTENT.get(), gas);
    }

    private boolean keepsGas() {
        BlockState state = getBlockState();
        return state.getBlock() instanceof IFluidVesselBlock vessel && vessel.keepsGas(state);
    }
}
