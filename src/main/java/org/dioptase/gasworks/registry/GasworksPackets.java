package org.dioptase.gasworks.registry;

import net.createmod.catnip.net.base.BasePacketPayload;
import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.content.logistics.gas.canister.CanisterDyeingPacket;

import java.util.Locale;

public enum GasworksPackets implements BasePacketPayload.PacketTypeProvider {

    // Server to Client
    GAS_CANISTER_DYEING(CanisterDyeingPacket.class, CanisterDyeingPacket.STREAM_CODEC),

    ;


    private final CatnipPacketRegistry.PacketType<?> type;

    <T extends BasePacketPayload> GasworksPackets(Class<T> clazz, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        String name = this.name().toLowerCase(Locale.ROOT);
        this.type = new CatnipPacketRegistry.PacketType<>(new CustomPacketPayload.Type<>(Gasworks.asResource(name)), clazz, codec);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> getType() {
        return (CustomPacketPayload.Type<T>) this.type.type();
    }

    public static void register() {
        CatnipPacketRegistry packetRegistry = new CatnipPacketRegistry(Gasworks.MOD_ID, 1);
        for (GasworksPackets packet : GasworksPackets.values()) {
            packetRegistry.registerPacket(packet.type);
        }
        packetRegistry.registerAllPackets();
    }
}
