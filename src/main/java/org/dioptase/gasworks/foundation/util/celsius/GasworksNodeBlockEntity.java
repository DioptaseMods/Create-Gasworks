package org.dioptase.gasworks.foundation.util.celsius;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import cute.ame.celsius.Fluid.BlockEntity.IFluidVesselBlockEntity;
import cute.ame.celsius.Fluid.Helper.VesselNodes;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class GasworksNodeBlockEntity extends SmartBlockEntity implements IFluidVesselBlockEntity {

    protected long nodeHandle = -1L;
    protected float burstPressure = 0.0f;

    public GasworksNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public long getNodeHandle() {
        return this.nodeHandle;
    }

    @Override
    public void setNodeHandle(long handle) {
        this.nodeHandle = handle;
        setChanged();
    }

    @Override
    public float getBurstPressure() {
        return this.burstPressure;
    }

    @Override
    public void setBurstPressure(float pressure) {
        this.burstPressure = pressure;
        setChanged();
    }

    protected boolean isNodeActive() {
        return true;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel serverLevel) {
            rollBurstPressure(serverLevel);
            if (isNodeActive()) {
                VesselNodes.onLoaded(serverLevel, this.worldPosition, this);
            } else {
                FluidLevelData.get(serverLevel).graph().track(this.worldPosition);
            }
        }
    }

    @Override
    public void remove() {
        if (this.level instanceof ServerLevel serverLevel) {
            VesselNodes.onUnloaded(serverLevel, this.worldPosition);
        }
        super.remove();
    }

    @Override
    public void onChunkUnloaded() {
        if (this.level instanceof ServerLevel serverLevel) {
            VesselNodes.onUnloaded(serverLevel, this.worldPosition);
        }
        super.onChunkUnloaded();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket) {
            tag.putLong("node", this.nodeHandle);
            tag.putFloat("burst", this.burstPressure);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket) {
            if (tag.contains("node")) {
                this.nodeHandle = tag.getLong("node");
            } else {
                this.nodeHandle = -1L;
            }
            this.burstPressure = tag.getFloat("burst");
        }
    }

    public @Nullable Double getMaximumPressure() {
        return null;
    }

    public @Nullable Double getMaximumTemperature() {
        return null;
    }
}
