package org.dioptase.gasworks.content.logistics.gas.tank;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.GasworksClient;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;
import org.dioptase.gasworks.registry.GasworksBlocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.valkyrienskies.kelvin.api.DuctNode;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.api.NodeBehaviorType;
import org.valkyrienskies.kelvin.api.nodes.TankDuctNode;
import org.valkyrienskies.kelvin.util.INodeBlock;

public class GasTankBlock extends Block implements INodeBlock, IWrenchable, IBE<GasTankBlockEntity> {
    public static final Property<Direction.Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty LARGE = BooleanProperty.create("large");

    public GasTankBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LARGE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(HORIZONTAL_AXIS, LARGE);
        super.createBlockStateDefinition(pBuilder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        if (pContext.getPlayer() == null || !pContext.getPlayer()
                .isShiftKeyDown()) {
            BlockState placedOn = pContext.getLevel()
                    .getBlockState(pContext.getClickedPos()
                            .relative(pContext.getClickedFace()
                                    .getOpposite()));
            Direction.Axis preferredAxis = getTankBlockAxis(placedOn);
            if (preferredAxis != null)
                return this.defaultBlockState()
                        .setValue(HORIZONTAL_AXIS, preferredAxis);
        }
        return this.defaultBlockState()
                .setValue(HORIZONTAL_AXIS, pContext.getHorizontalDirection()
                        .getAxis());
    }

    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
        if (pOldState.getBlock() == pState.getBlock())
            return;
        if (pIsMoving)
            return;
        withBlockEntityDo(pLevel, pPos, GasTankBlockEntity::updateConnectivity);
        nodePlace(pState, pLevel, pPos, pOldState, pIsMoving);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace()
                .getAxis()
                .isVertical()) {
            BlockEntity be = context.getLevel()
                    .getBlockEntity(context.getClickedPos());
            if (be instanceof GasTankBlockEntity gasTank) {
                ConnectivityHandler.splitMulti(gasTank);
                gasTank.removeController(true);
            }
            state = state.setValue(LARGE, false);
        }
        InteractionResult onWrenched = IWrenchable.super.onWrenched(state, context);
        return onWrenched;
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean pIsMoving) {
        nodeRemove(state, world, pos, newState, pIsMoving);
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof GasTankBlockEntity gasTankBE))
                return;
            world.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(gasTankBE);
        }
    }

    @Override
    public Class<GasTankBlockEntity> getBlockEntityClass() {
        return GasTankBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasTankBlockEntity> getBlockEntityType() {
        return GasworksBlockEntityTypes.GAS_TANK.get();
    }

//    @Override
//    public @NotNull DuctNode createNode(@NotNull DuctNodePos ductNodePos) {
//        return;
//    }

    @Override
    public void nodePlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean isMoving) {
        if (level.isClientSide) return;
        if (state.isAir() || !(state.getBlock() instanceof INodeBlock)) return;
        withBlockEntityDo(level, pos, blockEntity -> {
            Double size = (double) (blockEntity.getWidth() * blockEntity.getWidth() * blockEntity.getHeight());
            Gasworks.getKelvin(level).addNode(blockEntity.getDuctNodePosition(), createTankNode(blockEntity.getDuctNodePosition(), size));
        });
    }

    @Override
    public void nodeRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
        GasTankBlockEntity gasTankBE = (GasTankBlockEntity)level.getBlockEntity(pos);
        DuctNodePos nodePos = gasTankBE.getDuctNodePosition();
        if (!level.isClientSide) {
            Gasworks.getKelvin(level).removeNode(nodePos);
        } else {
            GasworksClient.getKelvinClient().removeNode(nodePos);
        }
    }

    public DuctNode createTankNode(DuctNodePos pos, Double size) {
        return new TankDuctNode(pos, NodeBehaviorType.TANK, size, 16375049.0, 1478.0, 80.0, 44.9);
    }

    @Nullable
    public static Direction.Axis getTankBlockAxis(BlockState state) {
        if (!isGasTank(state))
            return null;
        return state.getValue(HORIZONTAL_AXIS);
    }

    public static boolean isLarge(BlockState state) {
        if (!isGasTank(state))
            return false;
        return state.getValue(LARGE);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        Direction.Axis axis = state.getValue(HORIZONTAL_AXIS);
        return state.setValue(HORIZONTAL_AXIS, rot.rotate(Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE))
                .getAxis());
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirrorIn) {
        return state;
    }

    // Gas Tank (like vaults) are less noisy when placed in batch
    public static final SoundType SILENCED_METAL =
            new DeferredSoundType(0.1F, 1.5F, () -> SoundEvents.NETHERITE_BLOCK_BREAK, () -> SoundEvents.NETHERITE_BLOCK_STEP,
                    () -> SoundEvents.NETHERITE_BLOCK_PLACE, () -> SoundEvents.NETHERITE_BLOCK_HIT,
                    () -> SoundEvents.NETHERITE_BLOCK_FALL);

    @Override
    public SoundType getSoundType(BlockState state, LevelReader world, BlockPos pos, Entity entity) {
        SoundType soundType = super.getSoundType(state, world, pos, entity);
        if (entity != null && entity.getPersistentData()
                .contains("SilenceGasTankSound"))
            return SILENCED_METAL;
        return soundType;
    }

    public static boolean isGasTank(BlockState state) {
        return GasworksBlocks.GAS_TANK.has(state);
    }
}
