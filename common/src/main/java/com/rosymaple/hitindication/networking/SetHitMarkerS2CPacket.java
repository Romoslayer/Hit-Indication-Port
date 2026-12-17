package com.rosymaple.hitindication.networking;

import com.rosymaple.hitindication.HitIndication;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server to client: show a crit or kill marker at the crosshair. */
public record SetHitMarkerS2CPacket(int markerType) implements HitIndicationPacket {
    public static final ResourceLocation ID = HitIndication.id("set_hit_marker");

    public static SetHitMarkerS2CPacket read(FriendlyByteBuf buf) {
        return new SetHitMarkerS2CPacket(buf.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(markerType);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}
