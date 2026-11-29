package pl.eventowki.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import pl.eventowki.ApplyEventPayload;

/** Ekran 2: lista eventówek (ikona z teksturą + nazwa), wybór i przycisk "Zastosuj". Lista ze stronami. */
public class EventPickScreen extends Screen {
	private static final int COLUMNS = 2;
	private static final int ROWS = 6;
	private static final int PAGE_SIZE = COLUMNS * ROWS;
	private static final int CELL_W = 130;
	private static final int CELL_H = 24;
	private static final int ICON_SPACE = 22;

	private record Icon(int x, int y, ItemStack stack) {
	}

	private final Screen parent;
	private final List<ItemStack> items = EventSource.current();
	private final List<Icon> icons = new ArrayList<>();
	private int selected = -1;
	private int page = 0;

	public EventPickScreen(Screen parent) {
		super(Component.literal("Wybierz eventówkę"));
		this.parent = parent;
	}

	private int pageCount() {
		return Math.max(1, (this.items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
	}

	@Override
	protected void init() {
		this.icons.clear();

		int totalW = COLUMNS * (CELL_W + ICON_SPACE);
		int startX = (this.width - totalW) / 2;
		int startY = 40;

		int from = this.page * PAGE_SIZE;
		int to = Math.min(this.items.size(), from + PAGE_SIZE);
		for (int i = from; i < to; i++) {
			final int index = i;
			ItemStack template = this.items.get(i);
			int slot = i - from;
			int x = startX + (slot % COLUMNS) * (CELL_W + ICON_SPACE) + ICON_SPACE;
			int y = startY + (slot / COLUMNS) * CELL_H;

			Component name = template.getHoverName();
			Component label = i == this.selected ? Component.literal("> ").append(name) : name;
			this.addRenderableWidget(Button.builder(label, btn -> {
				this.selected = index;
				this.rebuildWidgets(); // odswiezamy zaznaczenie
			}).bounds(x, y, CELL_W, 20).build());

			this.icons.add(new Icon(x - ICON_SPACE + 2, y + 2, template));
		}

		int buttonsY = Math.min(this.height - 30, startY + ROWS * CELL_H + 12);

		if (pageCount() > 1) {
			Button prev = Button.builder(Component.literal("<"), btn -> {
				this.page--;
				this.rebuildWidgets();
			}).bounds(this.width / 2 - 105, buttonsY - 24, 20, 20).build();
			prev.active = this.page > 0;
			this.addRenderableWidget(prev);

			Button next = Button.builder(Component.literal(">"), btn -> {
				this.page++;
				this.rebuildWidgets();
			}).bounds(this.width / 2 + 85, buttonsY - 24, 20, 20).build();
			next.active = this.page < pageCount() - 1;
			this.addRenderableWidget(next);
		}

		Button apply = Button.builder(Component.literal("Zastosuj"), btn -> applySelected())
				.bounds(this.width / 2 - 105, buttonsY, 100, 20).build();
		apply.active = this.selected >= 0;
		this.addRenderableWidget(apply);

		this.addRenderableWidget(Button.builder(Component.literal("Wstecz"), btn -> this.onClose())
				.bounds(this.width / 2 + 5, buttonsY, 100, 20).build());
	}

	private void applySelected() {
		if (this.selected < 0 || this.selected >= this.items.size()) {
			return;
		}
		ClientPlayNetworking.send(new ApplyEventPayload(this.items.get(this.selected)));
		this.minecraft.gui.setScreen(null);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		String title = "Wybierz eventówkę" + (pageCount() > 1 ? " (" + (this.page + 1) + "/" + pageCount() + ")" : "");
		graphics.text(this.font, title, (this.width - this.font.width(title)) / 2, 20, 0xFFFFFFFF, true);

		for (Icon icon : this.icons) {
			graphics.item(icon.stack(), icon.x(), icon.y());
		}
	}
}
