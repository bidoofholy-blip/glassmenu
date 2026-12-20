package dev.glassmenu.gui;

import dev.glassmenu.GlassMenuClient;
import dev.glassmenu.module.Module;
import dev.glassmenu.module.Modules;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The menu: one frosted glass panel with a glass card and an iOS switch per module. */
public final class GlassScreen extends Screen {
	private static final int PANEL_W = 300;
	private static final int PAD = 14;
	private static final int HEADER_H = 40;
	private static final int ROW_H = 40;
	private static final int ROW_GAP = 6;
	private static final int FOOTER_H = 26;
	private static final int PANEL_RADIUS = 22;
	private static final int ROW_RADIUS = 14;

	private final float[] switchAnim = new float[Modules.ALL.size()];
	private final float[] hoverAnim = new float[Modules.ALL.size()];
	private float open; // 0..1 open animation
	private long lastNanos;

	// Layout, recomputed each frame so resizing the window just works.
	private int panelX, panelY, panelH;

	public GlassScreen() {
		super(Component.literal("Glass Menu"));
		for (int i = 0; i < switchAnim.length; i++) {
			switchAnim[i] = Modules.ALL.get(i).isEnabled() ? 1F : 0F;
		}
		lastNanos = System.nanoTime();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void layout() {
		panelH = PAD + HEADER_H + Modules.ALL.size() * (ROW_H + ROW_GAP) - ROW_GAP + FOOTER_H + PAD / 2;
		panelX = (this.width - PANEL_W) / 2;
		panelY = (this.height - panelH) / 2;
	}

	private int rowY(int index) {
		return panelY + PAD + HEADER_H + index * (ROW_H + ROW_GAP);
	}

	private int hoveredRow(double mouseX, double mouseY) {
		int rowX = panelX + PAD;
		int rowW = PANEL_W - PAD * 2;
		for (int i = 0; i < Modules.ALL.size(); i++) {
			int ry = rowY(i);
			if (mouseX >= rowX && mouseX < rowX + rowW && mouseY >= ry && mouseY < ry + ROW_H) return i;
		}
		return -1;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		// Vanilla draws the blurred world behind the menu; the glass sits on top of that.
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		long now = System.nanoTime();
		double dt = Math.min((now - lastNanos) / 1.0e9, 0.1);
		lastNanos = now;
		float ease = (float) (1.0 - Math.exp(-14.0 * dt));

		open += (1F - open) * ease;
		float t = Math.min(1F, open * 1.02F);
		float eased = 1F - (1F - t) * (1F - t) * (1F - t);
		Glass.alphaMul = eased;

		layout();
		int slide = Math.round((1F - eased) * 14F);
		int px = panelX;
		int py = panelY + slide;

		Glass.panel(graphics, px, py, PANEL_W, panelH, PANEL_RADIUS);

		// Header
		graphics.text(this.font, "Glass Menu", px + PAD + 4, py + PAD + 4, mulAlpha(0xFFFFFFFF), true);
		graphics.text(this.font, "Tap a card to toggle", px + PAD + 4, py + PAD + 17, mulAlpha(0xB0FFFFFF), false);

		int hovered = hoveredRow(mouseX, mouseY - slide);
		int rowX = px + PAD;
		int rowW = PANEL_W - PAD * 2;

		for (int i = 0; i < Modules.ALL.size(); i++) {
			Module module = Modules.ALL.get(i);
			int ry = rowY(i) + slide;

			switchAnim[i] += ((module.isEnabled() ? 1F : 0F) - switchAnim[i]) * ease;
			hoverAnim[i] += ((i == hovered ? 1F : 0F) - hoverAnim[i]) * ease;

			Glass.card(graphics, rowX, ry, rowW, ROW_H, ROW_RADIUS, hoverAnim[i]);
			graphics.text(this.font, module.name, rowX + 14, ry + 10, mulAlpha(0xFFFFFFFF), true);
			graphics.text(this.font, module.description, rowX + 14, ry + 22, mulAlpha(0xA8FFFFFF), false);
			Glass.toggle(graphics, rowX + rowW - 12 - 40, ry + (ROW_H - 24) / 2, switchAnim[i]);
		}

		// Footer hint
		Component hint = Component.literal("Press ").append(GlassMenuClient.OPEN_KEY.getTranslatedKeyMessage()).append(" or Esc to close");
		int hintW = this.font.width(hint);
		graphics.text(this.font, hint, px + (PANEL_W - hintW) / 2, py + panelH - PAD - 8, mulAlpha(0x90FFFFFF), false);

		Glass.alphaMul = 1F;
	}

	private static int mulAlpha(int argb) {
		return Glass.lerpColor(argb & 0x00FFFFFF, argb, Glass.alphaMul);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.buttonInfo().button() == 0) {
			int row = hoveredRow(event.x(), event.y() - Math.round((1F - open) * 14F));
			if (row >= 0) {
				Modules.ALL.get(row).toggle();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (GlassMenuClient.OPEN_KEY.matches(event)) {
			this.onClose();
			return true;
		}
		return super.keyPressed(event);
	}
}
