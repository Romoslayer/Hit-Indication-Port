package com.rosymaple.hitindication.networking;

import com.rosymaple.hitindication.HitIndication;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server to client: a hit indicator pointing at (x, y, z). */
public record AddHitIndicatorS2CPacket(double x, double y, double z, int indicatorType, int damagePercent, boolean negativeEffectPotion)
        implements HitIndicationPacket {
    public static final ResourceLocation ID = HitIndication.id("add_hit_indicator");

    public static AddHitIndicatorS2CPacket read(FriendlyByteBuf buf) {
        return new AddHitIndicatorS2CPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeVarInt(indicatorType);
        buf.writeVarInt(damagePercent);
        buf.writeBoolean(negativeEffectPotion);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}
