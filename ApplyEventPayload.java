package pl.eventowki;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Pakiet klient -> serwer: "nadaj przedmiotowi w mojej rece wyglad tego wzorca". */
public record ApplyEventPayload(ItemStack template) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ApplyEventPayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(EventowkiMod.MOD_ID, "apply_event"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ApplyEventPayload> CODEC = StreamCodec.composite(
			ItemStack.STREAM_CODEC, ApplyEventPayload::template,
			ApplyEventPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
