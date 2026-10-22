package org.dioptase.gasworks.content.logistics.gas.duct;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.equipment.wrench.IWrenchableWithBracket;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockRotation;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Helper.Airtight;
import org.dioptase.gasworks.util.celsius.GasworksVesselNodes;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import cute.ame.celsius.Fluid.Level.RoomLevelData;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;

public class GasDuctBlock extends PipeBlock implements SimpleWaterloggedBlock, IWrenchableWithBracket,
        IBE<GasDuctBlockEntity>, TransformableBlock, IFluidVesselBlock {

    private static final VoxelShape OCCLUSION_BOX = Block.box(3, 3, 3, 13, 13, 13);
    public static final MapCodec<GasDuctBlock> CODEC = RecordCodecBuilder.mapCodec(builder ->
            builder.group(
                    DuctTier.CODEC.fieldOf("tier").forGetter(GasDuctBlock::getTier),
                    propertiesCodec()
            ).apply(builder, GasDuctBlock::new)
    );

    protected final DuctTier tier;

    public GasDuctBlock(DuctTier tier, Properties properties) {
        super(5 / 16f, properties);
        this.tier = tier;
        this.registerDefaultState(super.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    public static GasDuctBlock copper(Properties properties) {
        return new GasDuctBlock(DuctTier.COPPER, properties);
    }

    public static GasDuctBlock industrialIron(Properties properties) {
        return new GasDuctBlock(DuctTier.INDUSTRIAL_IRON, properties);
    }

    public DuctTier getTier() {
        return this.tier;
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
        return (float) this.tier.maxPressure;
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
    public int bridgeNode(ServerLevel level, BlockPos pos, BlockState state) {
        for (Direction dir : Iterate.directions) {
            if (!isOpenAt(state, dir))
                continue;

            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);

            if (canConnectTo(level, neighborPos, neighborState, dir) || neighborState.getBlock() instanceof IFluidVesselBlock)
                continue;

            if (Airtight.seals(level, neighborPos, neighborState))
                continue;

            return RoomLevelData.get(level).attach(level, neighborPos);
        }
        return -1;
    }

    // --- Pipe and interaction logic ---

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (tryRemoveBracket(context))
            return InteractionResult.SUCCESS;

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();

        Axis axis = getAxis(world, pos, state);
        if (axis == null) {
            Vec3 clickLocation = context.getClickLocation()
                    .subtract(pos.getX(), pos.getY(), pos.getZ());
            double closest = Float.MAX_VALUE;
            Direction argClosest = Direction.UP;
            for (Direction direction : Iterate.directions) {
                if (clickedFace.getAxis() == direction.getAxis())
                    continue;
                Vec3 centerOf = Vec3.atCenterOf(direction.getNormal());
                double distance = centerOf.distanceToSqr(clickLocation);
                if (distance < closest) {
                    closest = distance;
                    argClosest = direction;
                }
            }
            axis = argClosest.getAxis();
        }

        if (clickedFace.getAxis() == axis)
            return InteractionResult.PASS;

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean tryRemoveBracket(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Optional<ItemStack> bracket = removeBracket(world, pos, false);
        BlockState blockState = world.getBlockState(pos);
        if (bracket.isPresent()) {
            Player player = context.getPlayer();
            if (!world.isClientSide && player != null && !player.isCreative())
                player.getInventory().placeItemBackInInventory(bracket.get());
            if (!world.isClientSide && isDuct(blockState)) {
                Axis preferred = getStraightPipeAxis(blockState);
                Direction preferredDirection =
                        preferred == null ? Direction.UP : Direction.get(AxisDirection.POSITIVE, preferred);
                BlockState updated = updateBlockState(blockState, preferredDirection, null, world, pos);
                if (updated != blockState) {
                    world.setBlockAndUpdate(pos, updated);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, LivingEntity pPlacer, ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
        AdvancementBehaviour.setPlacedBy(pLevel, pPos, pPlacer);
    }

    public BlockState getAxisState(Axis axis) {
        BlockState defaultState = defaultBlockState();
        for (Direction d : Iterate.directions)
            defaultState = defaultState.setValue(PROPERTY_BY_DIRECTION.get(d), d.getAxis() == axis);
        return defaultState;
    }

    @Nullable
    private Axis getAxis(BlockGetter world, BlockPos pos, BlockState state) {
        return getStraightPipeAxis(state);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        boolean blockTypeChanged = state.getBlock() != newState.getBlock();
        if (state != newState && !isMoving)
            removeBracket(world, pos, true).ifPresent(stack -> Block.popResource(world, pos, stack));
        if (!state.is(newState.getBlock())) {
            GasworksVesselNodes.onRemoved(world, pos, state);
        }
        if (state.hasBlockEntity() && (blockTypeChanged || !newState.hasBlockEntity()))
            world.removeBlockEntity(pos);
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, world, pos, oldState, isMoving);
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block otherBlock, BlockPos neighborPos,
                                boolean isMoving) {
        if (world.isClientSide)
            return;
        DebugPackets.sendNeighborsUpdatePacket(world, pos);

        Direction d = Direction.fromDelta(neighborPos.getX() - pos.getX(), neighborPos.getY() - pos.getY(), neighborPos.getZ() - pos.getZ());
        if (d != null) {
            BlockState neighborState = world.getBlockState(neighborPos);
            boolean canConnect = canConnectTo(world, neighborPos, neighborState, d);
            boolean currentlyOpen = isOpenAt(state, d);

            if (canConnect != currentlyOpen) {
                BlockState updated = updateBlockState(state, d, null, world, pos);
                if (updated != state) {
                    world.setBlock(pos, updated, Block.UPDATE_ALL);
                }
            }

            //Reevaluates the bridgeNode when a block blocking the opening is changed.
            if (currentlyOpen && world instanceof ServerLevel serverLevel) {
                FluidLevelData data = FluidLevelData.getIfPresent(serverLevel);
                if (data != null) {
                    data.graph().invalidate();
                }
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource r) {
    }

    public static boolean isDuct(BlockState state) {
        return state.getBlock() instanceof GasDuctBlock;
    }

    public static boolean isPipe(BlockState state) {
        return isDuct(state);
    }

    public static boolean canConnectTo(BlockAndTintGetter world, BlockPos neighbourPos, BlockState neighbour,
                                       Direction direction) {
        BracketedBlockEntityBehaviour bracket =
                BlockEntityBehaviour.get(world, neighbourPos, BracketedBlockEntityBehaviour.TYPE);
        if (isDuct(neighbour))
            return bracket == null || !bracket.isBracketPresent()
                    || getStraightPipeAxis(neighbour) == direction.getAxis();
        if (neighbour.getBlock() instanceof IFluidVesselBlock) {
            return true;
        }
        return false;
    }

    public static boolean shouldDrawRim(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction direction) {
        BlockPos offsetPos = pos.relative(direction);
        BlockState facingState = world.getBlockState(offsetPos);
        if (!isDuct(facingState))
            return true;
        if (!canConnectTo(world, offsetPos, facingState, direction))
            return true;
        return false;
    }

    public static boolean isOpenAt(BlockState state, Direction direction) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(direction));
    }

    public static boolean isCornerOrEndPipe(BlockAndTintGetter world, BlockPos pos, BlockState state) {
        return isDuct(state) && getStraightPipeAxis(state) == null
                && !shouldDrawCasing(world, pos, state);
    }

    public static boolean shouldDrawCasing(BlockAndTintGetter world, BlockPos pos, BlockState state) {
        if (!isDuct(state))
            return false;
        for (Axis axis : Iterate.axes) {
            int connections = 0;
            for (Direction direction : Iterate.directions)
                if (direction.getAxis() != axis && isOpenAt(state, direction))
                    connections++;
            if (connections > 2)
                return true;
        }
        return false;
    }

    public static Axis getStraightPipeAxis(BlockState state) {
        if (!isDuct(state))
            return null;
        Axis axisFound = null;
        int connections = 0;
        for (Axis axis : Iterate.axes) {
            Direction d1 = Direction.get(AxisDirection.NEGATIVE, axis);
            Direction d2 = Direction.get(AxisDirection.POSITIVE, axis);
            boolean openAt1 = isOpenAt(state, d1);
            boolean openAt2 = isOpenAt(state, d2);
            if (openAt1)
                connections++;
            if (openAt2)
                connections++;
            if (openAt1 && openAt2)
                if (axisFound != null)
                    return null;
                else
                    axisFound = axis;
        }
        return connections == 2 ? axisFound : null;
    }

    public static AttachmentTypes getRenderedRimAttachment(BlockAndTintGetter world, BlockPos pos, BlockState state,
                                                           Direction direction) {
        if (!isOpenAt(state, direction))
            return AttachmentTypes.NONE;

        BlockPos offsetPos = pos.relative(direction);
        BlockState facingState = world.getBlockState(offsetPos);

        if (isDuct(facingState)) {
            if (!shouldDrawRim(world, pos, state, direction)) {
                return getStraightPipeAxis(state) == direction.getAxis()
                        ? AttachmentTypes.CONNECTION
                        : AttachmentTypes.DETAILED_CONNECTION;
            }
            return AttachmentTypes.RIM;
        }

        if (facingState.getBlock() instanceof IFluidVesselBlock) {
            return AttachmentTypes.DRAIN;
        }

        return AttachmentTypes.RIM;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, BlockStateProperties.WATERLOGGED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel()
                .getFluidState(context.getClickedPos());
        return updateBlockState(defaultBlockState(), context.getNearestLookingDirection(), null, context.getLevel(),
                context.getClickedPos()).setValue(BlockStateProperties.WATERLOGGED,
                Boolean.valueOf(fluidState.getType() == Fluids.WATER));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor world,
                                  BlockPos pos, BlockPos neighbourPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        return updateBlockState(state, direction, direction.getOpposite(), world, pos);
    }

    public BlockState updateBlockState(BlockState state, Direction preferredDirection, @Nullable Direction ignore,
                                       BlockAndTintGetter world, BlockPos pos) {

        BracketedBlockEntityBehaviour bracket = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
        if (bracket != null && bracket.isBracketPresent())
            return state;

        BlockState prevState = state;
        int prevStateSides = (int) Arrays.stream(Iterate.directions)
                .map(PROPERTY_BY_DIRECTION::get)
                .filter(prevState::getValue)
                .count();

        // Update sides that are not ignored
        for (Direction d : Iterate.directions)
            if (d != ignore) {
                boolean shouldConnect = canConnectTo(world, pos.relative(d), world.getBlockState(pos.relative(d)), d);
                state = state.setValue(PROPERTY_BY_DIRECTION.get(d), shouldConnect);
            }

        // See if it has enough connections
        Direction connectedDirection = null;
        for (Direction d : Iterate.directions) {
            if (isOpenAt(state, d)) {
                if (connectedDirection != null)
                    return state;
                connectedDirection = d;
            }
        }

        // Add opposite end if only one connection
        if (connectedDirection != null)
            return state.setValue(PROPERTY_BY_DIRECTION.get(connectedDirection.getOpposite()), true);

        // If we can't connect to anything and weren't connected before, do nothing
        if (prevStateSides == 2)
            return prevState;

        // Use preferred
        return state.setValue(PROPERTY_BY_DIRECTION.get(preferredDirection), true)
                .setValue(PROPERTY_BY_DIRECTION.get(preferredDirection.getOpposite()), true);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false)
                : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public Optional<ItemStack> removeBracket(BlockGetter world, BlockPos pos, boolean inOnReplacedContext) {
        BracketedBlockEntityBehaviour behaviour =
                BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
        if (behaviour == null)
            return Optional.empty();
        BlockState bracket = behaviour.removeBracket(inOnReplacedContext);
        if (bracket == null)
            return Optional.empty();
        return Optional.of(new ItemStack(bracket.getBlock()));
    }

    @Override
    public BlockState updateAfterWrenched(BlockState state, UseOnContext context) {
        return IWrenchableWithBracket.super.updateAfterWrenched(state, context);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return FluidPipeBlockRotation.rotate(state, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return FluidPipeBlockRotation.mirror(state, mirror);
    }

    @Override
    public Class<GasDuctBlockEntity> getBlockEntityClass() {
        return GasDuctBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasDuctBlockEntity> getBlockEntityType() {
        return GasworksBlockEntityTypes.GAS_DUCT.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public BlockState transform(BlockState state, StructureTransform transform) {
        return FluidPipeBlockRotation.transform(state, transform);
    }

    @Override
    protected @NotNull MapCodec<? extends PipeBlock> codec() {
        return CODEC;
    }
}
