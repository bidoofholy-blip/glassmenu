package dev.glassmenu.module;

import java.util.List;

import net.minecraft.client.Minecraft;

/** All modules, in the order they appear in the menu. */
public final class Modules {
	public static final Xray XRAY = new Xray();
	public static final Freecam FREECAM = new Freecam();
	public static final Fullbright FULLBRIGHT = new Fullbright();
	public static final AutoTotem AUTO_TOTEM = new AutoTotem();
	public static final BlockHighlight BLOCK_HIGHLIGHT = new BlockHighlight();

	public static final List<Module> ALL = List.of(XRAY, FREECAM, FULLBRIGHT, AUTO_TOTEM, BLOCK_HIGHLIGHT);

	private Modules() {}

	public static void tick(Minecraft mc) {
		for (Module module : ALL) module.onTick(mc);
	}
}
