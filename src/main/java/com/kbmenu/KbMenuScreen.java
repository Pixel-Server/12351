package com.kbmenu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KbMenuScreen extends Screen {
	private ButtonWidget enabledButton;
	private ButtonWidget rightButton;
	private ButtonWidget leftButton;
	private ButtonWidget backButton;
	private ButtonWidget delayButton;
	private ButtonWidget bindButton;

	private boolean listening = false;
	private boolean armed = false;

	public KbMenuScreen() {
		super(Text.literal("Knockback Displacement"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int y = this.height / 2 - 60;

		enabledButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
			KbConfig cfg = KbConfig.get();
			cfg.enabled = !cfg.enabled;
			cfg.save();
			refresh();
		}).dimensions(cx - 100, y, 200, 20).build());

		rightButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> setDirection(KbConfig.Direction.RIGHT))
				.dimensions(cx - 100, y + 30, 64, 20).build());
		leftButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> setDirection(KbConfig.Direction.LEFT))
				.dimensions(cx - 32, y + 30, 64, 20).build());
		backButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> setDirection(KbConfig.Direction.BACK))
				.dimensions(cx + 36, y + 30, 64, 20).build());

		delayButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
			KbConfig cfg = KbConfig.get();
			cfg.delayTicks = cfg.delayTicks >= 3 ? 1 : cfg.delayTicks + 1;
			cfg.save();
			refresh();
		}).dimensions(cx - 100, y + 60, 200, 20).build());

		bindButton = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
			listening = true;
			armed = false;
			refresh();
		}).dimensions(cx - 100, y + 90, 200, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> this.close())
				.dimensions(cx - 100, y + 130, 200, 20).build());

		refresh();
	}

	private void setDirection(KbConfig.Direction direction) {
		KbConfig cfg = KbConfig.get();
		cfg.direction = direction;
		cfg.save();
		refresh();
	}

	private void refresh() {
		KbConfig cfg = KbConfig.get();
		enabledButton.setMessage(Text.literal("Macro: " + (cfg.enabled ? "AN" : "AUS")));
		rightButton.setMessage(dirText(KbConfig.Direction.RIGHT, cfg));
		leftButton.setMessage(dirText(KbConfig.Direction.LEFT, cfg));
		backButton.setMessage(dirText(KbConfig.Direction.BACK, cfg));
		delayButton.setMessage(Text.literal("Verzoegerung: " + cfg.delayTicks + " Tick(s)"));
		if (listening) {
			bindButton.setMessage(Text.literal("Druecke Taste... (ESC = Abbruch, Entf = loeschen)"));
		} else {
			bindButton.setMessage(Text.literal("Taste: " + keyName(cfg)));
		}
	}

	private Text dirText(KbConfig.Direction direction, KbConfig cfg) {
		boolean selected = cfg.direction == direction;
		return Text.literal(selected ? "> " + direction.label + " <" : direction.label);
	}

	private String keyName(KbConfig cfg) {
		if (cfg.keyCode < 0) return "Nicht gebunden";
		InputUtil.Type type = cfg.mouse ? InputUtil.Type.MOUSE : InputUtil.Type.KEYSYM;
		return type.createFromCode(cfg.keyCode).getLocalizedText().getString();
	}

	private void bind(int code, boolean mouse) {
		KbConfig cfg = KbConfig.get();
		cfg.keyCode = code;
		cfg.mouse = mouse;
		cfg.save();
		listening = false;
		refresh();
	}

	private boolean anythingPressed(long handle) {
		for (int b = 0; b <= GLFW.GLFW_MOUSE_BUTTON_LAST; b++) {
			if (GLFW.glfwGetMouseButton(handle, b) == GLFW.GLFW_PRESS) return true;
		}
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			if (GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS) return true;
		}
		return false;
	}

	/** Fragt per GLFW ab, welche Taste oder Maustaste gedrueckt wird (so gehen auch Maus-Seitentasten). */
	private void pollBinding() {
		long handle = GLFW.glfwGetCurrentContext();
		if (handle == 0L) return;

		// Erst warten, bis alles losgelassen ist (sonst wuerde der Klick auf den Button selbst gebunden).
		if (!armed) {
			armed = !anythingPressed(handle);
			return;
		}

		if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) {
			listening = false;
			refresh();
			return;
		}
		if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_DELETE) == GLFW.GLFW_PRESS) {
			bind(-1, false);
			return;
		}
		// Linke und rechte Maustaste (0 und 1) sind ausgeschlossen, damit man sich nicht aussperrt.
		for (int b = 2; b <= GLFW.GLFW_MOUSE_BUTTON_LAST; b++) {
			if (GLFW.glfwGetMouseButton(handle, b) == GLFW.GLFW_PRESS) {
				bind(b, true);
				return;
			}
		}
		for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
			if (k == GLFW.GLFW_KEY_ESCAPE || k == GLFW.GLFW_KEY_DELETE) continue;
			if (GLFW.glfwGetKey(handle, k) == GLFW.GLFW_PRESS) {
				bind(k, false);
				return;
			}
		}
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return !listening;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		if (listening) pollBinding();
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 85, 0xFFFFFFFF);
	}
}
