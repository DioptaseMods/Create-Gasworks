package org.dioptase.gasworks.util.kelvin;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.Gasworks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.valkyrienskies.kelvin.KelvinMod;
import org.valkyrienskies.kelvin.api.DuctNetwork;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.impl.DuctNetworkServer;
import org.valkyrienskies.kelvin.util.INodeBlock;
import org.valkyrienskies.kelvin.util.INodeBlockEntity;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

import java.util.List;

public abstract class GasworksNodeBlockEntity extends SmartBlockEntity implements INodeBlockEntity {

    @Nullable
    protected CompoundTag dataToLoad = null;

    public GasworksNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public @NotNull DuctNodePos getDuctNodePosition() {
        return KelvinExtensions.toDuctNodePos(this.worldPosition, this.level.dimension().location());
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (this.level == null || this.level.isClientSide) return;
        if (!isNodeActive()) return;

        DuctNodePos ductNodePos = getDuctNodePosition();
        try {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(this.level);
            if (this.dataToLoad != null && kelvin != null && kelvin.getNodeAt(ductNodePos) != null) {
                loadData(this.dataToLoad, ductNodePos, false);
                this.dataToLoad = null;
            } else if (this.dataToLoad != null) {
                BlockState blockState = getBlockState();
                if (blockState.getBlock() instanceof INodeBlock nodeBlock) {
                    nodeBlock.nodePlace(blockState, this.level, this.worldPosition, Blocks.AIR.defaultBlockState(), false);
                    kelvin.markLoaded(ductNodePos);
                }
            }
        } catch (Exception ignored) {
        }
    }

    protected boolean isNodeActive() {
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (this.level != null && !this.level.isClientSide) {
            try {
                DuctNodePos nodePos = getDuctNodePosition();
                Gasworks.getKelvin(this.level).removeNode(nodePos);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        if (!clientPacket && isNodeActive()) {
            try {
                DuctNetwork<?> kelvin = Gasworks.getKelvin(this.level);
                DuctNodePos pos = getDuctNodePosition();
                if (kelvin != null && kelvin.getNodeAt(pos) != null) {
                    saveData(tag, pos, false);
                }
            } catch (Exception ignored) {
            }
        }
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket && isNodeActive()) {
            this.dataToLoad = tag;
        }
    }

    public @Nullable Double getMaximumPressure() {
        return null;
    }

    public @Nullable Double getMaximumTemperature() {
        return null;
    }
}
