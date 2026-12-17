package com.rosymaple.hitindication.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * A server-to-client message. Minecraft 1.20.1 has no payload types or stream codecs (they came in
 * 1.20.5), so each message names its channel and writes itself to a byte buffer; the loader code
 * sends and receives the buffer.
 */
public interface HitIndicationPacket {
    ResourceLocation id();

    void write(FriendlyByteBuf buf);
}
