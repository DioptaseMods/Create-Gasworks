package org.dioptase.gasworks.content.logistics.gas.sensor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.dioptase.gasworks.registry.GasworksPartialModels;

public class SensorRenderer extends SafeBlockEntityRenderer<SensorBlockEntity> {
    public SensorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(SensorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource, int light, int overlay) {
        var state = be.getBlockState();
        var facing = switch (state.getValue(SensorBlock.FACE)) {
            case AttachFace.WALL -> state.getValue(SensorBlock.FACING).getOpposite();
            case FLOOR -> Direction.DOWN;
            case CEILING -> Direction.UP;
        };

        var buffer = CachedBuffers.partial(GasworksPartialModels.THERMOMETER_NEEDLE, state);
        prepareDial(buffer, facing, Mth.lerp(partialTicks, be.prevDialState, be.dialState), light)
                .renderInto(ms, bufferSource.getBuffer(RenderType.solid()));
    }

    private SuperByteBuffer prepareDial(SuperByteBuffer buffer, Direction facing, float progress, int light) {
        float dialPivotY = 5.75f / 16, dialPivotX = 10 / 16f;
        return rotateBuffer(buffer, facing).translate(dialPivotX, dialPivotY, 0)
                .rotateZ((float) (Math.PI / 2 * -progress))
                .translate(-dialPivotX, -dialPivotY, 0)
                .light(light);
    }

    private static SuperByteBuffer rotateBuffer(SuperByteBuffer buffer, Direction facing) {
        if(facing.getAxis() == Direction.Axis.Y) {
            return buffer.rotateXCenteredDegrees(facing == Direction.UP ? 90 : -90);
        } else {
            return buffer.rotateYCenteredDegrees(-facing.toYRot() - 180);
        }
    }
}
