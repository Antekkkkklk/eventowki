package pl.eventowki.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

import pl.eventowki.EventItems;

/** Stan po stronie klienta: co pokazujemy na liscie eventowek i co ostatnio widzielismy w menu serwera. */
public final class EventSource {
	private static final List<ItemStack> lastMenu = new ArrayList<>();
	private static List<ItemStack> scanned = null; // null = uzywamy wbudowanych

	private EventSource() {
	}

	/** Zapamietuje przedmioty z aktualnie otwartego okna (wolane co tick, dopoki okno jest otwarte). */
	public static void rememberMenu(List<ItemStack> items) {
		if (items.isEmpty()) {
			return;
		}
		lastMenu.clear();
		lastMenu.addAll(items);
	}

	public static boolean hasMenu() {
		return !lastMenu.isEmpty();
	}

	/** /eventowki: ostatnio widziane menu staje sie lista eventowek. */
	public static List<ItemStack> importLastMenu() {
		scanned = new ArrayList<>(lastMenu);
		return scanned;
	}

	public static void reset() {
		scanned = null;
	}

	public static List<ItemStack> current() {
		if (scanned != null) {
			return scanned;
		}
		List<ItemStack> builtIn = new ArrayList<>();
		for (EventItems.Entry entry : EventItems.ALL) {
			builtIn.add(EventItems.template(entry));
		}
		return builtIn;
	}
}
