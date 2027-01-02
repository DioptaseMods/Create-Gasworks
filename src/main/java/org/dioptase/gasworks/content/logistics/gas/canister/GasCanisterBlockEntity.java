package org.dioptase.gasworks.content.logistics.gas.canister;

import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Helper.VesselNodes;
import cute.ame.celsius.Fluid.Registry.FluidComponents;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.registry.GasworksBlocks;
import org.dioptase.gasworks.foundation.util.celsius.GasworksNodeBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import cute.ame.celsius.Fluid.Data.SimpleGasContent;

public class GasCanisterBlockEntity extends GasworksNodeBlockEntity {
    @Nullable
    private SimpleGasContent held = null;

    public static final int DEFAULT_COLOR = FastColor.ARGB32.opaque(16777215);
    public int color = DEFAULT_COLOR;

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
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (color != DEFAULT_COLOR) {
            tag.putInt("color", color);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!tag.contains("color", Tag.TAG_INT) || tag.getInt("color") == 0) {
            color = DEFAULT_COLOR;
        } else {
            color = tag.getInt("color");
        }
    }

    @Override
    public void setChanged() {
        if (this.getLevel() != null && !this.getLevel().isClientSide) {
            updateColor(this.color);
        }
        super.setChanged();
    }

    public void updateColor(int color) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            CatnipServices.NETWORK.sendToClientsTrackingChunk(serverLevel, new ChunkPos(worldPosition), new CanisterDyeingPacket(this, this.color));
        } else {
            this.color = color;
            level.sendBlockUpdated(worldPosition, level.getBlockState(worldPosition), level.getBlockState(worldPosition), 2);
        }
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentInput input) {
        super.applyImplicitComponents(input);
        if (input.get(DataComponents.DYED_COLOR) == null) {
            color = DEFAULT_COLOR;
        } else {
            color = input.get(DataComponents.DYED_COLOR).rgb();
        }
        if (!keepsGas())
            return;

        held = input.get(FluidComponents.GAS_CONTENT.get());
    }

    @Override
    protected void collectImplicitComponents(@NotNull DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (color != DEFAULT_COLOR) {
            components.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        }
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

    public static int getColor(BlockGetter level, BlockPos pos){
        if(level == null){
            return DEFAULT_COLOR;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if(blockEntity instanceof GasCanisterBlockEntity gasCanisterBlockEntity){
            return gasCanisterBlockEntity.color;
        } else {
            return DEFAULT_COLOR;
        }
    }

    public ItemStack getItem() {
        ItemStack itemstack = new ItemStack(GasworksBlocks.GAS_CANISTER);
        itemstack.applyComponents(this.collectComponents());
        return itemstack;
    }
}
