package org.dioptase.gasworks.content.logistics.gas.pipe;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.util.INodeBlockEntity;

import java.util.List;

public class GasPipeBlockEntity extends SmartBlockEntity implements INodeBlockEntity {
    public GasPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

    @Override
    public @NotNull DuctNodePos getDuctNodePosition() {
        return null;
    }

    @Override
    public boolean ensureNodeExists() {
        return false;
    }

    @Override
    public void saveData(@NotNull CompoundTag compoundTag, @NotNull DuctNodePos ductNodePos, boolean b) {

    }

    @Override
    public void loadData(@NotNull CompoundTag compoundTag, @NotNull DuctNodePos ductNodePos, boolean b) {

    }
}
