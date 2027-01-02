package org.dioptase.gasworks.content.logistics.gas.tank;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import cute.ame.celsius.Fluid.Data.FluidNodeStore;
import cute.ame.celsius.Fluid.Data.SpeciesTable;
import cute.ame.celsius.Fluid.Helper.VesselNodes;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import cute.ame.celsius.Fluid.Registry.FluidSpecies;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.foundation.util.celsius.GasworksNodeBlockEntity;

public class GasTankBlockEntity extends GasworksNodeBlockEntity implements IMultiBlockEntityContainer {

    protected BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int radius;
    protected int length;

    public GasTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        radius = 1;
        length = 1;
    }

    protected void updateConnectivity() {
        updateConnectivity = false;
        if (level == null || level.isClientSide())
            return;
        if (!isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    @Override
    public void tick() {
        super.tick();

        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            onPositionChanged();
            return;
        }

        if (updateConnectivity)
            updateConnectivity();
    }

    private void onPositionChanged() {
        removeController(true);
        lastKnownPos = worldPosition;
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public GasTankBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null || controller == null)
            return null;
        BlockEntity blockEntity = level.getBlockEntity(controller);
        if (blockEntity instanceof GasTankBlockEntity)
            return (GasTankBlockEntity) blockEntity;
        return null;
    }

    @Override
    public boolean isController() {
        return controller == null || (worldPosition.getX() == controller.getX()
                && worldPosition.getY() == controller.getY() && worldPosition.getZ() == controller.getZ());
    }

    @Override
    protected boolean isNodeActive() {
        return isController();
    }

    @Override
    public long getNodeHandle() {
        if (!isController()) {
            GasTankBlockEntity ctrl = getControllerBE();
            if (ctrl != null) {
                return ctrl.getNodeHandle();
            }
        }
        return this.nodeHandle;
    }

    @Override
    public void setNodeHandle(long handle) {
        if (isController()) {
            super.setNodeHandle(handle);
        } else {
            GasTankBlockEntity ctrl = getControllerBE();
            if (ctrl != null) {
                ctrl.setNodeHandle(handle);
            }
        }
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide() && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;

        // When becoming a slave, transfer any remaining gas to controller and destroy local node
        if (level instanceof ServerLevel serverLevel && this.nodeHandle != -1L) {
            FluidLevelData data = FluidLevelData.get(serverLevel);
            int oldNodeId = data.store().resolve(this.nodeHandle);
            if (oldNodeId != FluidNodeStore.INVALID) {
                BlockEntity ctrlEntity = level.getBlockEntity(controller);
                if (ctrlEntity instanceof GasTankBlockEntity ctrlBE) {
                    int ctrlNodeId = data.store().resolve(ctrlBE.getNodeHandle());
                    if (ctrlNodeId != FluidNodeStore.INVALID && ctrlNodeId != oldNodeId) {
                        SpeciesTable table = FluidSpecies.active();
                        for (int s = 0; s < table.size(); s++) {
                            float amt = data.store().amount(oldNodeId, s);
                            if (amt > 0) {
                                data.store().add(ctrlNodeId, s, amt);
                            }
                        }
                        data.touch(ctrlNodeId);
                    }
                }
                data.store().destroy(oldNodeId);
            }
            this.nodeHandle = -1L;
        }

        this.controller = controller;
        invalidateCapabilities();
        setChanged();
        sendData();
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        radius = 1;
        length = 1;

        BlockState state = getBlockState();
        if (GasTankBlock.isGasTank(state)) {
            state = state.setValue(GasTankBlock.LARGE, false);
            getLevel().setBlock(worldPosition, state, Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        }

        if (level instanceof ServerLevel serverLevel) {
            FluidLevelData data = FluidLevelData.get(serverLevel);
            if (!keepContents) {
                if (this.nodeHandle != -1L) {
                    int oldNodeId = data.store().resolve(this.nodeHandle);
                    if (oldNodeId != FluidNodeStore.INVALID) {
                        data.store().destroy(oldNodeId);
                    }
                    this.nodeHandle = -1L;
                }
            }
            if (this.nodeHandle == -1L) {
                VesselNodes.onLoaded(serverLevel, worldPosition, this);
            }
            data.graph().invalidate();
        }

        invalidateCapabilities();
        setChanged();
        sendData();
    }

    @Override
    public void remove() {
        if (this.level instanceof ServerLevel serverLevel) {
            if (isController() && this.nodeHandle != -1L) {
                FluidLevelData data = FluidLevelData.get(serverLevel);
                int nodeId = data.store().resolve(this.nodeHandle);
                if (nodeId != FluidNodeStore.INVALID) {
                    data.store().destroy(nodeId);
                }
            }
        }
        super.remove();
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);

        BlockPos controllerBefore = controller;
        int prevSize = radius;
        int prevLength = length;

        updateConnectivity = compound.contains("Uninitialized");

        lastKnownPos = null;
        if (compound.contains("LastKnownPos"))
            lastKnownPos = NBTHelper.readBlockPos(compound, "LastKnownPos");

        controller = null;
        if (compound.contains("Controller"))
            controller = NBTHelper.readBlockPos(compound, "Controller");

        if (compound.contains("Size"))
            radius = compound.getInt("Size");
        if (compound.contains("Length"))
            length = compound.getInt("Length");

        boolean changeOfController =
                controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
        if (hasLevel() && (changeOfController || prevSize != radius || prevLength != length))
            level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);

        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController())
            compound.put("Controller", NbtUtils.writeBlockPos(controller));

        if (isController()) {
            compound.putInt("Size", radius);
            compound.putInt("Length", length);
        }

        super.write(compound, registries, clientPacket);
    }

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = this.getBlockState();
        if (GasTankBlock.isGasTank(state)) {
            level.setBlock(getBlockPos(), state.setValue(GasTankBlock.LARGE, radius > 2), Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }

        if (level instanceof ServerLevel serverLevel) {
            FluidLevelData data = FluidLevelData.get(serverLevel);

            if (isController()) {
                int totalBlocks = this.radius * this.radius * this.length;
                float totalVolumeLitres = totalBlocks * 1000.0f;

                int nodeId = data.store().resolve(this.nodeHandle);
                if (nodeId == FluidNodeStore.INVALID) {
                    nodeId = data.store().create(totalVolumeLitres, cute.ame.celsius.Core.Thermal.Ambient.of(serverLevel).temperatureK());
                    this.nodeHandle = data.store().handle(nodeId);
                } else {
                    data.store().setVolume(nodeId, totalVolumeLitres);
                    data.touch(nodeId);
                }
                data.graph().invalidate();
            } else {
                if (this.nodeHandle != -1L) {
                    int oldNodeId = data.store().resolve(this.nodeHandle);
                    if (oldNodeId != FluidNodeStore.INVALID) {
                        data.store().destroy(oldNodeId);
                    }
                    this.nodeHandle = -1L;
                }
            }
        }

        invalidateCapabilities();
        setChanged();
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return getMainAxisOf(this);
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        if (longAxis == Direction.Axis.Y) return getMaxWidth();
        return getMaxLength(width);
    }

    public static int getMaxLength(int radius) {
        return radius * 4;
    }

    @Override
    public int getMaxWidth() {
        return 3;
    }

    @Override
    public int getWidth() {
        if (isController())
            return radius;
        GasTankBlockEntity controllerBE = getControllerBE();
        return controllerBE != null ? controllerBE.getWidth() : radius;
    }

    @Override
    public int getHeight() {
        if (isController())
            return length;
        GasTankBlockEntity controllerBE = getControllerBE();
        return controllerBE != null ? controllerBE.getHeight() : length;
    }

    @Override
    public void setWidth(int width) {
        this.radius = width;
    }

    @Override
    public void setHeight(int height) {
        this.length = height;
    }
}
