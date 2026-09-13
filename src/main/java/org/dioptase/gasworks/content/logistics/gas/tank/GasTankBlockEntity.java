package org.dioptase.gasworks.content.logistics.gas.tank;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlockEntity;
import org.dioptase.gasworks.util.kelvin.GasworksNodeBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.kelvin.api.DuctNetwork;
import org.valkyrienskies.kelvin.api.DuctNode;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.api.NodeBehaviorType;
import org.valkyrienskies.kelvin.api.nodes.PipeDuctNode;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

import java.util.HashSet;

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
    public @NotNull DuctNodePos getDuctNodePosition() {
        BlockPos ctrl = getController();
        if (ctrl == null) ctrl = this.worldPosition;
        if (this.level != null) {
            return KelvinExtensions.toDuctNodePos(ctrl, this.level.dimension().location());
        }
        return KelvinExtensions.toDuctNodePos(ctrl);
    }

    @Override
    protected boolean isNodeActive() {
        return isController();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide() && isController()) {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (kelvin != null) {
                DuctNodePos ductPos = getDuctNodePosition();
                DuctNode node = kelvin.getNodeAt(ductPos);
                double expectedVolume = (double) (getWidth() * getWidth() * getHeight());
                if (node == null) {
                    kelvin.addNode(ductPos, new PipeDuctNode(ductPos, NodeBehaviorType.PIPE, new HashSet<>(), expectedVolume, 16375049.0, 1478.0, 80.0, 44.9));
                } else if (node.getVolume() != expectedVolume) {
                    kelvin.removeNode(ductPos);
                    kelvin.addNode(ductPos, new PipeDuctNode(ductPos, NodeBehaviorType.PIPE, new HashSet<>(), expectedVolume, 16375049.0, 1478.0, 80.0, 44.9));
                }
            }
        }
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public GasTankBlockEntity getControllerBE() {
        if (isController())
            return this;
        BlockEntity blockEntity = level.getBlockEntity(controller);
        if (blockEntity instanceof GasTankBlockEntity)
            return (GasTankBlockEntity) blockEntity;
        return null;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.getX() == controller.getX()
                && worldPosition.getY() == controller.getY() && worldPosition.getZ() == controller.getZ();
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && !level.isClientSide() && !controller.equals(this.controller)) {
            if (isController()) {
                DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
                if (kelvin != null) {
                    kelvin.removeNode(KelvinExtensions.toDuctNodePos(worldPosition, level.dimension().location()));
                }
            }
        }
        if (level != null && level.isClientSide() && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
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

        DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
        if (kelvin != null) {
            DuctNodePos ductPos = KelvinExtensions.toDuctNodePos(worldPosition, level.dimension().location());
            kelvin.removeNode(ductPos);
            kelvin.addNode(ductPos, new PipeDuctNode(ductPos, NodeBehaviorType.PIPE, new HashSet<>(), 1.0, 16375049.0, 1478.0, 80.0, 44.9));
        }

        invalidateCapabilities();
        setChanged();
        sendData();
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

        compound.putInt("Size", radius);
        compound.putInt("Length", length);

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

        // Synchronize controller's Kelvin node with the new multiblock volume
        if (level != null && !level.isClientSide()) {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (kelvin != null) {
                DuctNodePos ductPos = getDuctNodePosition();
                double totalVolume = (double) (getWidth() * getWidth() * getHeight());
                kelvin.removeNode(ductPos);
                kelvin.addNode(ductPos, new PipeDuctNode(ductPos, NodeBehaviorType.PIPE, new HashSet<>(), totalVolume, 16375049.0, 1478.0, 80.0, 44.9));
            }
            notifyConnectedDucts();
        }
        invalidateCapabilities();
        setChanged();
    }

    public void notifyConnectedDucts() {
        if (level == null || level.isClientSide()) return;
        int width = getWidth();
        int height = getHeight();
        Direction.Axis axis = getMainConnectionAxis();
        for (int l = 0; l < height; l++) {
            for (int w1 = 0; w1 < width; w1++) {
                for (int w2 = 0; w2 < width; w2++) {
                    BlockPos partPos = switch (axis) {
                        case X -> worldPosition.offset(l, w1, w2);
                        case Y -> worldPosition.offset(w1, l, w2);
                        case Z -> worldPosition.offset(w1, w2, l);
                    };
                    for (Direction dir : Iterate.directions) {
                        BlockEntity be = level.getBlockEntity(partPos.relative(dir));
                        if (be instanceof GasDuctBlockEntity duct) {
                            duct.syncEdges();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void destroy() {
        if (level != null && !level.isClientSide() && isController()) {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (kelvin != null) {
                kelvin.removeNode(getDuctNodePosition());
            }
        }
        super.destroy();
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
        if (isController() || radius > 1)
            return radius;
        GasTankBlockEntity controllerBE = getControllerBE();
        return controllerBE != null ? controllerBE.getWidth() : radius;
    }

    @Override
    public int getHeight() {
        if (isController() || length > 1)
            return length;
        GasTankBlockEntity controllerBE = getControllerBE();
        return controllerBE != null ? controllerBE.getHeight() : length;
    }

    @Override
    public void setHeight(int height) {
        this.length = height;
    }

    @Override
    public void setWidth(int width) {
        this.radius = width;
    }
}
