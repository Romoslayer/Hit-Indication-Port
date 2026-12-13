package com.rosymaple.hitindication.neoforge;

import com.rosymaple.hitindication.client.HitIndicationHud;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;

/**
 * Registers the indicator HUD layer above every other layer. Minecraft 26.4 version; before 26.4 the event
 * was {@code RegisterGuiLayersEvent}.
 */
final class NeoForgeHudLayer {
    private NeoForgeHudLayer() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterHudLayersEvent event) ->
                event.registerAboveAll(HitIndicationHud.LAYER_ID, HitIndicationHud::render));
    }
}
