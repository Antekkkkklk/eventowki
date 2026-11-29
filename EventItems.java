package pl.eventowki;

import java.util.List;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Lista eventowek. Zeby dodac nowa:
 *  1) dodaj wpis do ALL (id musi byc malymi literami, bez spacji),
 *  2) wrzuc teksture 16x16 do src/main/resources/assets/eventowki/textures/item/<id>.png,
 *  3) dodaj plik src/main/resources/assets/eventowki/items/<id>.json
 *     oraz src/main/resources/assets/eventowki/models/item/<id>.json (skopiuj istniejace i zmien id).
 */
public final class EventItems {
	public record Entry(String id, String name, int color) {
		public Identifier modelId() {
			return Identifier.fromNamespaceAndPath(EventowkiMod.MOD_ID, this.id);
		}
	}

	public static final List<Entry> ALL = List.of(
			new Entry("ogien", "Eventówka Ognia", 0xFF5522),
			new Entry("lod", "Eventówka Lodu", 0x55CCFF),
			new Entry("natura", "Eventówka Natury", 0x55CC55),
			new Entry("krolewska", "Eventówka Królewska", 0xFFCC00),
			new Entry("mrok", "Eventówka Mroku", 0xAA55FF)
	);

	private EventItems() {
	}

	public static Entry byId(String id) {
		for (Entry entry : ALL) {
			if (entry.id().equals(id)) {
				return entry;
			}
		}
		return null;
	}

	/** Zmienia wyglad i nazwe przedmiotu (komponenty item_model + custom_name). Przedmiot zostaje tym samym przedmiotem. */
	public static void apply(ItemStack stack, Entry entry) {
		stack.set(DataComponents.ITEM_MODEL, entry.modelId());
		stack.set(DataComponents.CUSTOM_NAME,
				Component.literal(entry.name()).withStyle(style -> style.withItalic(false).withColor(entry.color())));
	}

	/** Wzorzec (szablon wygladu) dla wbudowanej eventowki. */
	public static ItemStack template(Entry entry) {
		ItemStack stack = new ItemStack(Items.STICK);
		apply(stack, entry);
		return stack;
	}

	/** Kopiuje sam wyglad (model, custom_model_data, nazwe) z wzorca na przedmiot docelowy. */
	public static void copyAppearance(ItemStack from, ItemStack to) {
		copy(DataComponents.ITEM_MODEL, from, to);
		copy(DataComponents.CUSTOM_MODEL_DATA, from, to);
		copy(DataComponents.CUSTOM_NAME, from, to);
		copy(DataComponents.ITEM_NAME, from, to);
	}

	/** Maly wzorzec z przedmiotu (tylko komponenty wygladu) - lekki do wyslania przez siec. */
	public static ItemStack minimalTemplate(ItemStack source) {
		ItemStack stack = new ItemStack(source.getItem());
		copyAppearance(source, stack);
		return stack;
	}

	private static <T> void copy(DataComponentType<T> type, ItemStack from, ItemStack to) {
		T value = from.get(type);
		if (value != null) {
			to.set(type, value);
		} else {
			to.remove(type);
		}
	}
}
