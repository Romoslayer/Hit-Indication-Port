package com.rosymaple.hitindication.neoforge;

import com.rosymaple.hitindication.client.HitIndicationHud;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * Registers the indicator HUD layer above every other layer. Minecraft 26.2 and 26.3 version; NeoForge
 * 26.4 renamed the event to {@code RegisterHudLayersEvent}.
 */
final class NeoForgeHudLayer {
    private NeoForgeHudLayer() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent event) ->
                event.registerAboveAll(HitIndicationHud.LAYER_ID, HitIndicationHud::render));
    }
}
