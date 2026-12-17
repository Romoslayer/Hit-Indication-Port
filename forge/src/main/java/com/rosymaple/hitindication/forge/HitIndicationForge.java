package com.rosymaple.hitindication.forge;

import com.rosymaple.hitindication.HitIndication;
import com.rosymaple.hitindication.event.HitEvents;
import com.rosymaple.hitindication.latesthits.ClientLatestHits;
import com.rosymaple.hitindication.networking.AddHitIndicatorS2CPacket;
import com.rosymaple.hitindication.networking.SetHitMarkerS2CPacket;
import com.rosymaple.hitindication.networking.HitIndicationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod(HitIndication.MODID)
public final class HitIndicationForge {
    private static final String PROTOCOL = "1";

    // Optional on both sides: vanilla clients can join a server running the mod, and a client with
    // it can join a server without it.
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(HitIndication.id("main"),
            () -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    static {
        // The handlers run on the client's main thread.
        CHANNEL.messageBuilder(AddHitIndicatorS2CPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AddHitIndicatorS2CPacket::write)
                .decoder(AddHitIndicatorS2CPacket::read)
                .consumerMainThread((packet, context) -> ClientLatestHits.addHitIndicator(packet.x(), packet.y(), packet.z(),
                        packet.indicatorType(), packet.damagePercent(), packet.negativeEffectPotion()))
                .add();
        CHANNEL.messageBuilder(SetHitMarkerS2CPacket.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SetHitMarkerS2CPacket::write)
                .decoder(SetHitMarkerS2CPacket::read)
                .consumerMainThread((packet, context) -> ClientLatestHits.setHitMarker(packet.markerType()))
                .add();
    }

    public HitIndicationForge() {
        HitIndication.setPlatform(new HitIndication.Platform() {
            @Override
            public void sendToPlayer(ServerPlayer player, HitIndicationPacket packet) {
                HitIndicationForge.sendToPlayer(player, packet);
            }

            // Forge's Player#blockUsingShield asks the attacker's weapon, so modded weapons can
            // disable shields too.
            @Override
            public boolean disablesShield(LivingEntity attacker, LivingEntity blocker) {
                return attacker.getMainHandItem().canDisableShield(blocker.getUseItem(), blocker, attacker);
            }
        });

        // Lowest priority, so these see the outcome after every other mod has had its say. A
        // cancelled event stops before reaching them.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onShieldBlock);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onDamage);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onDeath);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onCriticalHit);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onProjectileImpact);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, HitIndicationForge::onEffectAdded);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END)
                HitEvents.onServerTickEnd();
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> HitEvents.onServerStopped());

        if (FMLEnvironment.dist == Dist.CLIENT)
            HitIndicationForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
    }

    private static void sendToPlayer(ServerPlayer player, HitIndicationPacket packet) {
        // Players whose client does not have the mod are simply skipped.
        if (CHANNEL.isRemotePresent(player.connection.connection))
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    // Fired while LivingEntity#hurt works out how much a shield stops; the hit goes on after.
    private static void onShieldBlock(ShieldBlockEvent event) {
        if (event.getBlockedDamage() > 0.0F && !event.getEntity().level().isClientSide())
            HitEvents.onBlocked(event.getEntity(), event.getDamageSource());
    }

    // Fired once armor, enchantments and absorption have been applied, just before the health
    // drops, also for fatal hits: the amount is what the health loses. A hit a shield stopped
    // completely never gets here, matching vanilla's own "did this hit land" test.
    private static void onDamage(LivingDamageEvent event) {
        if (!event.getEntity().level().isClientSide())
            HitEvents.onDamageTaken(event.getEntity(), event.getSource(), event.getAmount());
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide())
            HitEvents.onKill(event.getEntity(), event.getSource());
    }

    // Fired when the attack is worked out, as in the original and on NeoForge. Same test as
    // ForgeHooks#getCriticalHit.
    private static void onCriticalHit(CriticalHitEvent event) {
        boolean critical = event.getResult() == Event.Result.ALLOW
                || (event.isVanillaCritical() && event.getResult() == Event.Result.DEFAULT);
        if (critical && event.getEntity() instanceof ServerPlayer player)
            HitEvents.onCriticalHit(player);
    }

    // A cancelled impact never reaches this lowest-priority listener. Forge 47.4 also lets mods change
    // the impact result, which NeoForge 47.1 (built from these same sources) does not have; when the
    // potion then does not shatter it applies no effects, so marking it here is harmless.
    private static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof ThrownPotion potion)
            HitEvents.onPotionImpact(potion);
    }

    // Posted once the effect has passed the entity's immunities and MobEffectEvent.Applicable.
    private static void onEffectAdded(MobEffectEvent.Added event) {
        HitEvents.onEffectApplied(event.getEntity(), event.getEffectInstance(), event.getEffectSource());
    }
}
