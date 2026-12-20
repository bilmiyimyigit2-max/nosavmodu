package com.nosavmodu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class NoSavClient implements ClientModInitializer {
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosavmodu.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "key.categories.nosavmodu"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            NoSavState.setOwner(client.player != null ? client.player.getUuid() : null);

            while (toggleKey.wasPressed()) {
                boolean on = NoSavState.toggle();
                if (client.inGameHud != null) {
                    client.inGameHud.setOverlayMessage(
                            Text.literal("nosavmodu: " + (on ? "ON" : "OFF")), false);
                }
            }
        });
    }
}
