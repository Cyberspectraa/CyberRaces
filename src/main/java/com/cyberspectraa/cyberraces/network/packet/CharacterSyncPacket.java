package com.cyberspectraa.cyberraces.network.packet;

import com.cyberspectraa.cyberraces.client.ClientCharacterState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record CharacterSyncPacket(
    UUID playerId,
    boolean created,
    String raceId,
    boolean undead,
    String evolutionId,
    int featureStyle,
    int featureColor,
    int earHeight,
    int earSpread,
    int earTilt,
    int bodySourceColor,
    int bodyTargetColor,
    int bodyTolerance,
    String gender
) {
    public static void encode(CharacterSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUUID(packet.playerId);
        buffer.writeBoolean(packet.created);
        buffer.writeUtf(packet.raceId, 32);
        buffer.writeBoolean(packet.undead);
        buffer.writeUtf(packet.evolutionId, 48);
        buffer.writeVarInt(packet.featureStyle);
        buffer.writeInt(packet.featureColor);
        buffer.writeInt(packet.earHeight);
        buffer.writeInt(packet.earSpread);
        buffer.writeInt(packet.earTilt);
        buffer.writeInt(packet.bodySourceColor);
        buffer.writeInt(packet.bodyTargetColor);
        buffer.writeVarInt(packet.bodyTolerance);
        buffer.writeUtf(packet.gender,24);
    }

    public static CharacterSyncPacket decode(FriendlyByteBuf buffer) {
        return new CharacterSyncPacket(
            buffer.readUUID(),
            buffer.readBoolean(),
            buffer.readUtf(32),
            buffer.readBoolean(),
            buffer.readUtf(48),
            buffer.readVarInt(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readInt(),
            buffer.readVarInt(),
            buffer.readUtf(24)
        );
    }

    public static void handle(
        CharacterSyncPacket packet,
        Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();
        ClientCharacterState.apply(
            packet.playerId,
            packet.created,
            packet.raceId,
            packet.undead,
            packet.evolutionId,
            packet.featureStyle,
            packet.featureColor,
            packet.earHeight,
            packet.earSpread,
            packet.earTilt,
            packet.bodySourceColor,
            packet.bodyTargetColor,
            packet.bodyTolerance,
            com.cyberspectraa.cyberraces.character.CharacterAppearance.Gender.parse(packet.gender)
        );
        context.setPacketHandled(true);
    }
}
