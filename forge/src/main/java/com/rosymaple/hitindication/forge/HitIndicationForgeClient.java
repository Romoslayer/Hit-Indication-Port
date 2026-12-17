package com.rosymaple.hitindication.forge;

import com.rosymaple.hitindication.client.HitIndicationHud;
import com.rosymaple.hitindication.client.ModKeyBindings;
import com.rosymaple.hitindication.config.HitIndicatorClientConfigs;
import com.rosymaple.hitindication.latesthits.ClientLatestHits;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.ModLoadingContext;

/** Client-only setup, called from {@link HitIndicationForge} on the physical client only. */
final class HitIndicationForgeClient {
    private HitIndicationForgeClient() {
    }

    static void init(IEventBus modBus) {

        // The client config only matters on the client, so dedicated servers never load it.
        ForgeClientConfig config = new ForgeClientConfig();
        modBus.addListener(EventPriority.NORMAL, false, ModConfigEvent.Loading.class, config::onConfigEvent);
        modBus.addListener(EventPriority.NORMAL, false, ModConfigEvent.Reloading.class, config::onConfigEvent);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ForgeClientConfig.SPEC, "hitindication-client.toml");
        HitIndicatorClientConfigs.set(config);

        modBus.addListener((RegisterKeyMappingsEvent event) -> ModKeyBindings.create().forEach(event::register));
        // Above every other overlay, so the indicators draw over the whole HUD, as in the original.
        modBus.addListener((RegisterGuiOverlaysEvent event) -> event.registerAboveAll(HitIndicationHud.LAYER_ID.getPath(),
                (gui, graphics, partialTick, screenWidth, screenHeight) -> HitIndicationHud.render(graphics, partialTick)));

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.START)
                ModKeyBindings.onClientTick(Minecraft.getInstance());
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientLatestHits.clear());
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if(event.getLevel() instanceof ClientLevel)
                ClientLatestHits.clear();
        });
    }
}
