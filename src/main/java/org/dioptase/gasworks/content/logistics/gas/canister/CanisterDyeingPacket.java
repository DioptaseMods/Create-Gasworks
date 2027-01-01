package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.foundation.networking.BlockEntityDataPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import org.dioptase.gasworks.registry.GasworksPackets;

public class CanisterDyeingPacket extends BlockEntityDataPacket<GasCanisterBlockEntity> {

    private final int color;

    public CanisterDyeingPacket(BlockPos pos, int color) {
        super(pos);
        this.color = color;
    }

    public static final StreamCodec<ByteBuf, CanisterDyeingPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, packet -> packet.pos,
            ByteBufCodecs.INT, packet -> packet.color,
            CanisterDyeingPacket::new
    );

    @Override
    protected void handlePacket(GasCanisterBlockEntity blockEntity) {
        Level world = Minecraft.getInstance().level;
        if (world == null) return;
        blockEntity.color = color;
        world.sendBlockUpdated(pos, world.getBlockState(pos), world.getBlockState(pos), 2);
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return GasworksPackets.GAS_CANISTER_DYEING;
    }
}
