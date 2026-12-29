package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.client.screen.BioGeneratorScreen;
import com.gourdanium.client.screen.DnaSmasherScreen;
import com.gourdanium.client.screen.ChaosEffectsScreen;
import com.gourdanium.client.screen.PumpkinHarvesterScreen;
import com.gourdanium.core.ChaosGearEffect;
import com.gourdanium.core.ChaosSetEffect;
import com.gourdanium.network.ChaosTogglePayload;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;
import com.gourdanium.core.ElementType;
import com.gourdanium.core.OreCropType;
import com.gourdanium.registry.ModBlocks;
import com.gourdanium.registry.ModEntities;
import com.gourdanium.registry.ModMenus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import java.util.List;

@Mod(value = Gourdanium.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Gourdanium.MOD_ID, value = Dist.CLIENT)
public class GourdaniumClient {
    public static final KeyMapping.Category GOURDANIUM_KEY_CAT = new KeyMapping.Category(Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "general"));
    public static final KeyMapping CHAOS_EFFECTS_KEY = new KeyMapping("key.gourdanium.chaos_effects", KeyConflictContext.IN_GAME, KeyModifier.SHIFT, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, GOURDANIUM_KEY_CAT);

    public GourdaniumClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        for (ElementType element : ElementType.values()) {
            int argbColor = 0xFF000000 | element.getColor();
            event.register(List.of(_ -> argbColor), ModBlocks.ELEMENTAL_ORES.get(element).get());
        }

        for (OreCropType crop : OreCropType.values()) {
            if (crop == OreCropType.CHAOS) continue;
            int argbColor = 0xFF000000 | crop.getColor();
            event.register(List.of(_ -> argbColor), ModBlocks.ORE_STEMS.get(crop).get(), ModBlocks.ATTACHED_ORE_STEMS.get(crop).get());
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(ModEntities.GOURDIAN.get(), GourdianRenderer::new); event.registerEntityRenderer(ModEntities.GOURDIAN_ACOLYTE.get(), GourdianAcolyteRenderer::new); }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) { event.registerLayerDefinition(GourdianModel.LAYER_LOCATION, GourdianModel::createBodyLayer); }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.DNA_SMASHER_MENU.get(), DnaSmasherScreen::new);
        event.register(ModMenus.BIO_GENERATOR_MENU.get(), BioGeneratorScreen::new);
        event.register(ModMenus.PUMPKIN_HARVESTER_MENU.get(), PumpkinHarvesterScreen::new);
    }

    @SubscribeEvent
    public static void registerClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(ChaosTogglePayload.TYPE, ChaosTogglePayload::handleClient);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) { event.registerCategory(GOURDANIUM_KEY_CAT); event.register(CHAOS_EFFECTS_KEY); }
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (CHAOS_EFFECTS_KEY.consumeClick()) {
            int aM = ChaosSetEffect.getMask(mc.player), tM = ChaosGearEffect.getToolMask(mc.player), sM = ChaosGearEffect.getSwordMask(mc.player);
            ChaosGearEffect.HeldChaosGear held = ChaosGearEffect.detectHeld(mc.player);
            if (held == ChaosGearEffect.HeldChaosGear.TOOL) mc.setScreen(new ChaosEffectsScreen(ChaosEffectsScreen.Mode.TOOL, aM, tM, sM));
            else if (held == ChaosGearEffect.HeldChaosGear.SWORD) mc.setScreen(new ChaosEffectsScreen(ChaosEffectsScreen.Mode.SWORD, aM, tM, sM));
            else if (ChaosSetEffect.isWearingFullChaosSet(mc.player)) mc.setScreen(new ChaosEffectsScreen(ChaosEffectsScreen.Mode.ARMOR, aM, tM, sM));
            else mc.player.sendOverlayMessage(Component.literal("Hold a Chaos Tool/Sword or wear the full Chaos Set to configure effects!").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}