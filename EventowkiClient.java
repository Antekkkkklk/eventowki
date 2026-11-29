package pl.eventowki.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.Command;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import pl.eventowki.EventItems;
import pl.eventowki.EventowkiMod;

public class EventowkiClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(EventowkiMod.MOD_ID, "main"));

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.eventowki.open_menu",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_GRAVE, // klawisz ` (nad Tab, obok 1)
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				if (client.player != null) {
					client.gui.setScreen(new EventMainScreen(Component.literal("Eventówki")));
				}
			}
			scanOpenMenu(client);
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommands.literal("eventowki")
						.executes(ctx -> {
							if (!EventSource.hasMenu()) {
								ctx.getSource().sendFeedback(Component.literal(
										"Nie widziałem jeszcze żadnego menu. Otwórz menu serwera z eventówkami, zamknij je i wpisz /eventowki."));
								return Command.SINGLE_SUCCESS;
							}
							List<ItemStack> items = EventSource.importLastMenu();
							ctx.getSource().sendFeedback(Component.literal("Wczytano eventówek: " + items.size()));
							for (ItemStack item : items) {
								ctx.getSource().sendFeedback(Component.literal(" - ").append(item.getHoverName()));
							}
							return Command.SINGLE_SUCCESS;
						})
						.then(ClientCommands.literal("reset").executes(ctx -> {
							EventSource.reset();
							ctx.getSource().sendFeedback(Component.literal("Przywrócono wbudowane eventówki."));
							return Command.SINGLE_SUCCESS;
						}))));
	}

	/** Gdy otwarte jest okno z pojemnikiem (menu serwera), zapamietujemy jego przedmioty (bez ekwipunku gracza). */
	private static void scanOpenMenu(Minecraft client) {
		if (client.player == null || !(client.gui.screen() instanceof AbstractContainerScreen<?> screen)) {
			return;
		}
		List<ItemStack> found = new ArrayList<>();
		for (Slot slot : screen.getMenu().slots) {
			if (slot.container == client.player.getInventory()) {
				continue;
			}
			ItemStack stack = slot.getItem();
			if (stack.isEmpty()) {
				continue;
			}
			ItemStack template = EventItems.minimalTemplate(stack);
			boolean duplicate = false;
			for (ItemStack existing : found) {
				if (ItemStack.isSameItemSameComponents(existing, template)) {
					duplicate = true;
					break;
				}
			}
			if (!duplicate) {
				found.add(template);
			}
		}
		EventSource.rememberMenu(found);
	}
}
