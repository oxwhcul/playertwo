package dev.playertwo.mc;

import dev.playertwo.mc.client.CompanionRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Only loaded on the physical client. */
final class ForgeClient {
    private ForgeClient() {}

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(PlayerTwoForge.type(), CompanionRenderer::new));
    }
}
