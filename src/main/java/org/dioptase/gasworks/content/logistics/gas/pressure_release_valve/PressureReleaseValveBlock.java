package org.dioptase.gasworks.content.logistics.gas.pressure_release_valve;

import cute.ame.celsius.Fluid.Block.FluidVesselBlock;
import cute.ame.celsius.Fluid.Block.IFluidVesselBlock;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PressureReleaseValveBlock extends Block implements IFluidVesselBlock {
    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public PressureReleaseValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any()
                .setValue(FACE, AttachFace.WALL)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockState base = defaultBlockState();

        return switch (clicked) {
            case UP -> base.setValue(FACE, AttachFace.FLOOR).setValue(FACING, context.getHorizontalDirection());
            case DOWN -> base.setValue(FACE, AttachFace.CEILING).setValue(FACING, context.getHorizontalDirection());
            default -> base.setValue(FACE, AttachFace.WALL).setValue(FACING, clicked);
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (!(level instanceof ServerLevel serverLevel)) return;

        FluidLevelData data = FluidLevelData.get(serverLevel);
        if (data != null) data.graph().invalidate();
    }

    @Override
    public int bridgeFlow(BlockState state) {
        return FluidVesselBlock.BRIDGE_TO_ROOM;
    }

    //TODO
//    @Override
//    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
//        return super.getShape(state, level, pos, context);
//    }


    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.relative(opening(state).getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, opening(state));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public static Direction opening(BlockState state) {
        return switch (state.getValue(FACE)) {
            case FLOOR -> Direction.UP;
            case WALL -> Direction.DOWN;
            case CEILING -> state.getValue(FACING);
        };
    }

    public static BlockPos mouth(BlockPos pos, BlockState state) {
        return pos.relative(opening(state));
    }

    @Override
    public int ports(BlockState state) {
        return ALL_PORTS & ~IFluidVesselBlock.port(opening(state));
    }

    @Override
    public @Nullable BlockPos roomMouth(BlockPos pos, BlockState state) {
        return IFluidVesselBlock.super.roomMouth(pos, state);
    }

    @Override
    public float getVolumeLitres() {
        return 0;
    }

    @Override
    public boolean merges() {
        return false;
    }

    @Override
    public float getConductance() {
        return 0;
    }

    @Override
    public float getNominalBurstPressure() {
        return 0;
    }
}
