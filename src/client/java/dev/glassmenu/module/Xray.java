package dev.glassmenu.module;

import net.minecraft.world.level.block.Block;

/**
 * Hides every block face except those of ore blocks. The actual culling happens in BlockMixin
 * (Block#shouldRenderFace); this class only owns the on/off state and reloads the chunk meshes.
 */
public final class Xray extends Module {
	public Xray() {
		super("Xray", "See ores through solid blocks");
	}

	public boolean shouldRender(Block block) {
		return Targets.contains(block);
	}

	@Override
	protected void onEnable() {
		reloadChunks();
	}

	@Override
	protected void onDisable() {
		reloadChunks();
	}
}
