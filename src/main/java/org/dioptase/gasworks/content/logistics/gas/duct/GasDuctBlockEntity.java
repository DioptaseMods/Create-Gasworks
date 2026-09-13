package org.dioptase.gasworks.content.logistics.gas.duct;

import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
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
import org.valkyrienskies.kelvin.util.INodeBlockEntity;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

import java.util.List;

public class GasDuctBlockEntity extends GasworksNodeBlockEntity implements TransformableBlockEntity {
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

    public void connectEdge(Direction direction, BlockPos neighborPos) {
        if (level == null || level.isClientSide()) return;
        DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
        if (kelvin == null) return;

        DuctNodePos selfPos = getDuctNodePosition();
        DuctNodePos targetPos = KelvinExtensions.toDuctNodePos(neighborPos, level.dimension().location());
        kelvin.removeEdge(selfPos, targetPos);

        PipeDuctEdge edge = new PipeDuctEdge(
                ConnectionType.PIPE,
                selfPos,
                targetPos,
                0.125, // radius
                1.0,   // length
                0.0,   // currentFlowRate
                false  // unloaded
        );
        kelvin.addEdge(selfPos, targetPos, edge);
    }

    public void disconnectEdge(Direction direction, BlockPos neighborPos) {
        if (level == null || level.isClientSide()) return;
        DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
        if (kelvin == null) return;

        DuctNodePos selfPos = getDuctNodePosition();
        DuctNodePos targetPos = KelvinExtensions.toDuctNodePos(neighborPos, level.dimension().location());
        kelvin.removeEdge(selfPos, targetPos);
    }

    @Override
    public void destroy() {
        if (level != null && !level.isClientSide()) {
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (kelvin != null) {
                for (Direction dir : Direction.values()) {
                    disconnectEdge(dir, worldPosition.relative(dir));
                }
                kelvin.removeNode(getDuctNodePosition());
            }
        }
        super.destroy();
    }

    private boolean canHaveBracket(BlockState state) {
        return true;
    }
}
