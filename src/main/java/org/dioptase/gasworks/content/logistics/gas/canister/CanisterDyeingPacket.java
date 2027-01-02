package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.foundation.networking.BlockEntityDataPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.dioptase.gasworks.registry.GasworksPackets;

public class CanisterDyeingPacket extends BlockEntityDataPacket<GasCanisterBlockEntity> {

    private final int color;

    public CanisterDyeingPacket(GasCanisterBlockEntity blockEntity, int color) {
        this(blockEntity.getBlockPos(), color);
    }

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
        blockEntity.updateColor(color);
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return GasworksPackets.GAS_CANISTER_DYEING;
    }
}
