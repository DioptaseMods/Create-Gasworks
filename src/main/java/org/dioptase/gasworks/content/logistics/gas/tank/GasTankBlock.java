package org.dioptase.gasworks.content.logistics.gas.tank;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import org.dioptase.gasworks.content.logistics.gas.duct.GasDuctBlock;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;
import org.dioptase.gasworks.util.celsius.GasworksVesselNodes;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION;

public class GasTankBlock extends Block implements IFluidVesselBlock, IWrenchable, IBE<GasTankBlockEntity> {
    public static final Property<Direction.Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty LARGE = BooleanProperty.create("large");
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final BooleanProperty UP;
    public static final BooleanProperty DOWN;
    static {
        NORTH = BlockStateProperties.NORTH;
        EAST = BlockStateProperties.EAST;
        SOUTH = BlockStateProperties.SOUTH;
        WEST = BlockStateProperties.WEST;
        UP = BlockStateProperties.UP;
        DOWN = BlockStateProperties.DOWN;
    }

    public GasTankBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LARGE, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(UP, false)
                .setValue(DOWN, false)
        );
    }

    // --- IFluidVesselBlock implementation ---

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
        int mask = 0;
        for (Direction dir : Iterate.directions) {
            if (isOpenAt(state, dir)) {
                mask |= IFluidVesselBlock.port(dir);
            }
        }
        return mask;
    }

    @Override
    public boolean offersPort(BlockGetter level, BlockPos pos, BlockState state, Direction face) {
        BlockPos neighbor = pos.relative(face);
        BlockState neighborState = level.getBlockState(neighbor);
        return !GasTankBlock.isGasTank(neighborState);
    }

    private boolean isOpenAt(BlockState state, Direction dir) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(dir));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(HORIZONTAL_AXIS, LARGE, NORTH, EAST, SOUTH, WEST, UP, DOWN);
        super.createBlockStateDefinition(pBuilder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        BlockState axis = this.defaultBlockState()
                .setValue(HORIZONTAL_AXIS, pContext.getHorizontalDirection()
                        .getAxis());
        if (pContext.getPlayer() == null || !pContext.getPlayer()
                .isShiftKeyDown()) {
            BlockState placedOn = pContext.getLevel()
                    .getBlockState(pContext.getClickedPos()
                            .relative(pContext.getClickedFace()
                                    .getOpposite()));
            Direction.Axis preferredAxis = getTankBlockAxis(placedOn);
            if (preferredAxis != null)
                axis = this.defaultBlockState()
                        .setValue(HORIZONTAL_AXIS, preferredAxis);
        }

        return updateBlockState(axis, null, pContext.getLevel(), pContext.getClickedPos());
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (world.isClientSide)
            return;
        DebugPackets.sendNeighborsUpdatePacket(world, pos);

        Direction d = Direction.fromDelta(neighborPos.getX() - pos.getX(), neighborPos.getY() - pos.getY(), neighborPos.getZ() - pos.getZ());
        if (d != null) {
            BlockState neighborState = world.getBlockState(neighborPos);
            boolean canConnect = canConnectTo(world, neighborPos, neighborState, d);
            boolean currentlyOpen = isOpenAt(state, d);

            if (canConnect != currentlyOpen) {
                BlockState updated = updateBlockState(state,null, world, pos);
                if (updated != state) {
                    world.setBlock(pos, updated, Block.UPDATE_ALL);
                    if (world instanceof ServerLevel serverLevel) {
                        FluidLevelData data = FluidLevelData.getIfPresent(serverLevel);
                        if (data != null) {
                            data.graph().invalidate();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
        if (pOldState.getBlock() == pState.getBlock())
            return;
        if (pIsMoving)
            return;
        withBlockEntityDo(pLevel, pPos, GasTankBlockEntity::updateConnectivity);
    }

    public static boolean canConnectTo(BlockAndTintGetter world, BlockPos neighbourPos, BlockState neighbour, Direction direction) {
        return GasDuctBlock.isDuct(neighbour) && GasDuctBlock.isOpenAt(neighbour, direction.getOpposite());
    }

    public BlockState updateBlockState(BlockState state, @Nullable Direction ignore,
                                       BlockAndTintGetter world, BlockPos pos) {
        for (Direction d : Iterate.directions)
            if (d != ignore) {
                boolean shouldConnect = canConnectTo(world, pos.relative(d), world.getBlockState(pos.relative(d)), d);
                state = state.setValue(PROPERTY_BY_DIRECTION.get(d), shouldConnect);
            }
        return state;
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
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean pIsMoving) {
        if (!state.is(newState.getBlock())) {
            GasworksVesselNodes.onRemoved(world, pos, state);
        }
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

    public static boolean isGasTank(BlockState state) {
        return state.getBlock() instanceof GasTankBlock;
    }
}
