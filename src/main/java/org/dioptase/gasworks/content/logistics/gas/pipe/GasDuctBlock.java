package org.dioptase.gasworks.content.logistics.gas.pipe;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.kelvin.api.DuctNode;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.util.INodeBlock;

public class GasDuctBlock extends PipeBlock implements INodeBlock, IBE<GasDuctBlockEntity>, SimpleWaterloggedBlock, IWrenchable {
    public GasDuctBlock(Properties properties) {
        super(5/16f, properties);
    }

    @Override
    public Class<GasDuctBlockEntity> getBlockEntityClass() {
        return GasDuctBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasDuctBlockEntity> getBlockEntityType() {
        return null;
    }

    @Override
    public void nodePlace(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos, @NotNull BlockState blockState1, boolean b) {

    }

    @Override
    public void nodeAddClient(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos) {

    }

    @Override
    public void nodeRemoveClient(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos) {

    }

    @Override
    public void nodeRemove(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos, @NotNull BlockState blockState1, boolean b) {

    }

    @Override
    public @NotNull DuctNode createNode(@NotNull DuctNodePos ductNodePos) {
        return null;
    }

    @Override
    public boolean canConnectTo(@NotNull BlockPos blockPos, @NotNull BlockPos blockPos1, @NotNull Direction direction, @NotNull BlockGetter blockGetter) {
        return false;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return null;
    }
}
