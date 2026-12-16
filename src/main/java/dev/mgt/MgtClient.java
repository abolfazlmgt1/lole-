
package dev.mgt;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.EnumSet;
import java.util.Set;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import org.lwjgl.glfw.GLFW;

public class MgtClient implements ClientModInitializer {

    private final Set<Module> held = EnumSet.noneOf(Module.class);

    private boolean nightVisionAdded;

    @Override
    public void onInitializeClient() {

        Config.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(
                        Identifier.fromNamespaceAndPath(
                                "mgtclient", "main"
                        )
                );

        KeyMapping open = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.mgtclient.gui",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {

            while (open.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new ClickGui());
                }
            }

            tick(mc);
        });
    }

    private void tick(Minecraft mc) {

        for (Module m : Module.values()) {

            boolean down =
                    mc.screen == null
                    && m.key >= 0
                    && InputConstants.isKeyDown(
                            mc.getWindow(), m.key
                    );

            if (down && held.add(m)) {
                m.enabled = !m.enabled;
                Config.save();
            } else if (!down) {
                held.remove(m);
            }
        }

        var player = mc.player;

        if (player == null) {
            nightVisionAdded = false;
            return;
        }

        // Sprint
        if (Module.SPRINT.enabled
                && mc.screen == null
                && mc.options.keyUp.isDown()
                && !player.isShiftKeyDown()
                && !player.isUsingItem()
                && !player.horizontalCollision
                && player.getFoodData().getFoodLevel() > 6) {

            player.setSprinting(true);
        }

        // Fullbright
        if (Module.FULLBRIGHT.enabled) {

            if (!player.hasEffect(MobEffects.NIGHT_VISION)) {

                player.addEffect(
                        new MobEffectInstance(
                                MobEffects.NIGHT_VISION,
                                400,
                                0,
                                false,
                                false,
                                false
                        )
                );

                nightVisionAdded = true;
            }

        } else if (nightVisionAdded) {

            player.removeEffect(MobEffects.NIGHT_VISION);
            nightVisionAdded = false;
        }
    }
}
