package dev.headbar;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class HeadBar implements ClientModInitializer {
    private static final int WIDTH = 182;
    private static final int TOP = 4;        // change if it overlaps another HUD mod
    private static final float HALF_VIEW = 60f;
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("headbar", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.headbar.toggle", InputConstants.KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) enabled = !enabled;
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("headbar", "bar"), HeadBar::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || mc.level == null) return;

        float pt = delta.getGameTimeDeltaPartialTick(true);
        Vec3 me = mc.player.getPosition(pt);
        float yaw = mc.player.getViewYRot(pt);
        int left = (graphics.guiWidth() - WIDTH) / 2;

        graphics.fill(left, TOP + 3, left + WIDTH, TOP + 6, 0x90000000);

        for (AbstractClientPlayer other : mc.level.players()) {
            // Same hiding rules players expect from the vanilla bar
            if (other == mc.player || other.isSpectator() || other.isInvisible() || other.isCrouching()) continue;

            Vec3 pos = other.getPosition(pt);
            float target = (float) Math.toDegrees(Math.atan2(-(pos.x - me.x), pos.z - me.z));
            float angle = Mth.wrapDegrees(target - yaw);
            if (Math.abs(angle) > HALF_VIEW) continue;

            int x = left + WIDTH / 2 + Math.round(angle / HALF_VIEW * (WIDTH / 2 - 4));
            PlayerFaceExtractor.extractRenderState(graphics, other.getSkin(), x - 4, TOP, 8);
        }
    }
}
