package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Helper.VesselNodes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;

public class GasCanisterBlock extends Block implements IBE<GasCanisterBlockEntity>, IFluidVesselBlock, IWrenchable {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);
    public GasCanisterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public float getVolumeLitres() {
        return 1000.0f;
    }

    @Override
    public boolean merges() {
        return false;
    }

    @Override
    public float getConductance() {
        return 1.0f;
    }

    @Override
    public float getNominalBurstPressure() {
        return 16375049.0f;
    }

    @Override
    public int ports(BlockState state) {
        return IFluidVesselBlock.port(Direction.UP);
    }

    @Override
    public boolean keepsGas(BlockState state) {
        return true;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            VesselNodes.onRemoved(level, pos, state);
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        ItemStack stack;
        if (blockEntity instanceof GasCanisterBlockEntity gasCanisterBlockEntity) {
            stack = gasCanisterBlockEntity.getItem();
        } else {
            stack = super.getCloneItemStack(level, pos, state);
        }

        return stack;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<GasCanisterBlockEntity> getBlockEntityClass() {
        return GasCanisterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasCanisterBlockEntity> getBlockEntityType() {
        return GasworksBlockEntityTypes.GAS_CANISTER.get();
    }
}
