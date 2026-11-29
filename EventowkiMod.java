package pl.eventowki;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class EventowkiMod implements ModInitializer {
	public static final String MOD_ID = "eventowki";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(ApplyEventPayload.TYPE, ApplyEventPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ApplyEventPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();

			ItemStack held = player.getMainHandItem();
			if (held.isEmpty()) {
				player.sendSystemMessage(Component.literal("Trzymaj w ręce przedmiot, który chcesz zamienić w eventówkę."));
				return;
			}

			// Zmiana dzieje sie na serwerze, wiec widza ja wszyscy gracze (maja miec mod / paczke zasobow z teksturami).
			EventItems.copyAppearance(payload.template(), held);
		});
	}
}
