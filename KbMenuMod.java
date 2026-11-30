package com.kbmenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public class KbMenuMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KbConfig.load();

		ClientTickEvents.START_CLIENT_TICK.register(KnockbackMacro::tick);

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal("kbmenu").executes(context -> {
					MinecraftClient client = context.getSource().getClient();
					// Erst im naechsten Tick oeffnen, sonst schliesst der Chat das Menue wieder.
					client.send(() -> client.setScreen(new KbMenuScreen()));
					return 1;
				})));
	}
}
