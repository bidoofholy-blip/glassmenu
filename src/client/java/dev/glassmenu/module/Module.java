package dev.glassmenu.module;

import net.minecraft.client.Minecraft;

/** Base class for every toggleable feature shown in the menu. */
public abstract class Module {
	public final String name;
	public final String description;
	private boolean enabled;

	protected Module(String name, String description) {
		this.name = name;
		this.description = description;
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final void setEnabled(boolean value) {
		if (value == enabled) return;
		enabled = value;
		if (value) onEnable(); else onDisable();
	}

	protected void onEnable() {}

	protected void onDisable() {}

	/** Called every client tick, whether or not the module is enabled. */
	public void onTick(Minecraft mc) {}

	protected static void reloadChunks() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.levelExtractor != null) {
			mc.levelExtractor.allChanged();
		}
	}
}
