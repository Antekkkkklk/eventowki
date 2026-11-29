package pl.eventowki.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Ekran 1: menu z jednym przyciskiem "Zmień na eventówkę". */
public class EventMainScreen extends Screen {
	public EventMainScreen(Component title) {
		super(title);
	}

	@Override
	protected void init() {
		Button change = Button.builder(Component.literal("Zmień na eventówkę"),
				btn -> this.minecraft.gui.setScreen(new EventPickScreen(this))
		).bounds(this.width / 2 - 80, this.height / 2 - 10, 160, 20).build();
		this.addRenderableWidget(change);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		String title = "Eventówki";
		graphics.text(this.font, title, (this.width - this.font.width(title)) / 2, this.height / 2 - 50, 0xFFFFFFFF, true);

		ItemStack held = this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
		if (held.isEmpty()) {
			String hint = "Weź do ręki przedmiot, który chcesz zamienić";
			graphics.text(this.font, hint, (this.width - this.font.width(hint)) / 2, this.height / 2 - 30, 0xFFFF5555, true);
		} else {
			graphics.item(held, this.width / 2 - 8, this.height / 2 - 36);
		}
	}
}
