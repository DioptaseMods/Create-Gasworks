package org.dioptase.gasworks.content.logistics.gas.duct;

import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.util.kelvin.GasworksNodeBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.valkyrienskies.kelvin.api.ConnectionType;
import org.valkyrienskies.kelvin.api.DuctNetwork;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.api.edges.PipeDuctEdge;
import org.valkyrienskies.kelvin.util.INodeBlock;
import org.valkyrienskies.kelvin.util.INodeBlockEntity;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

import java.util.EnumMap;
import java.util.List;

public class GasDuctBlockEntity extends GasworksNodeBlockEntity implements TransformableBlockEntity {

    private final EnumMap<Direction, DuctNodePos> connectedEdges = new EnumMap<>(Direction.class);

    public GasDuctBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new BracketedBlockEntityBehaviour(this, this::canHaveBracket));
    }

    @Override
    public void transform(BlockEntity be, StructureTransform transform) {
        BracketedBlockEntityBehaviour bracketBehaviour = getBehaviour(BracketedBlockEntityBehaviour.TYPE);
        if (bracketBehaviour != null) {
            bracketBehaviour.transformBracket(transform);
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide()) {
            syncEdges();
        }
    }

    public void syncEdges() {
        if (level == null || level.isClientSide()) return;
        DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
        if (kelvin == null) return;

        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof GasDuctBlock)) return;

        DuctNodePos selfPos = getDuctNodePosition();

        for (Direction direction : Iterate.directions) {
            boolean isOpen = GasDuctBlock.isOpenAt(state, direction);
            DuctNodePos currentTarget = connectedEdges.get(direction);

            if (isOpen) {
                BlockPos neighborPos = worldPosition.relative(direction);
                BlockEntity neighborBE = level.getBlockEntity(neighborPos);
                DuctNodePos targetPos = null;

                if (neighborBE instanceof INodeBlockEntity nodeBE) {
                    targetPos = nodeBE.getDuctNodePosition();
                } else if (level.getBlockState(neighborPos).getBlock() instanceof INodeBlock) {
                    targetPos = KelvinExtensions.toDuctNodePos(neighborPos, level.dimension().location());
                }

                if (targetPos != null && !targetPos.equals(selfPos)) {
                    if (currentTarget == null || !currentTarget.equals(targetPos)) {
                        if (currentTarget != null) {
                            kelvin.removeEdge(selfPos, currentTarget);
                        }
                        PipeDuctEdge edge = new PipeDuctEdge(
                                ConnectionType.PIPE,
                                selfPos,
                                targetPos,
                                0.5,
                                1.0,
                                0.0,
                                false
                        );
                        kelvin.addEdge(selfPos, targetPos, edge);
                        connectedEdges.put(direction, targetPos);
                    }
                } else if (currentTarget != null) {
                    kelvin.removeEdge(selfPos, currentTarget);
                    connectedEdges.remove(direction);
                }
            } else {
                if (currentTarget != null) {
                    kelvin.removeEdge(selfPos, currentTarget);
                    connectedEdges.remove(direction);
                }
            }
        }
    }

    @Override
    public void destroy() {
        if (level != null && !level.isClientSide()) {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (kelvin != null) {
                DuctNodePos selfPos = getDuctNodePosition();
                for (DuctNodePos targetPos : connectedEdges.values()) {
                    kelvin.removeEdge(selfPos, targetPos);
                }
                connectedEdges.clear();
                kelvin.removeNode(selfPos);
            }
        }
        super.destroy();
    }

    private boolean canHaveBracket(BlockState state) {
        return true;
    }
}
