package dev.glassmenu.module;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/**
 * Draws a coloured, see-through box over every ore within range. The scan runs on the tick thread;
 * the rendering side (dev.glassmenu.render.BlockHighlightRenderer) just reads the latest result.
 */
public final class BlockHighlight extends Module {
	public record Hit(int x, int y, int z, int rgb) {}

	private static final int RADIUS = 24;
	private static final int SCAN_INTERVAL_TICKS = 10;
	/** Hard cap so the staged vertex buffer in the renderer never overflows. */
	public static final int MAX_HITS = 1200;

	private volatile List<Hit> hits = List.of();
	private int tickCounter;

	public BlockHighlight() {
		super("Block Highlight", "Outlines ores through walls");
	}

	public List<Hit> getHits() {
		return isEnabled() ? hits : List.of();
	}

	@Override
	protected void onDisable() {
		hits = List.of();
	}

	@Override
	public void onTick(Minecraft mc) {
		if (!isEnabled()) return;
		ClientLevel level = mc.level;
		LocalPlayer player = mc.player;
		if (level == null || player == null) {
			hits = List.of();
			return;
		}
		if (tickCounter++ % SCAN_INTERVAL_TICKS != 0) return;

		BlockPos center = player.blockPosition();
		int minY = Math.max(level.getMinY(), center.getY() - RADIUS);
		int maxY = Math.min(level.getMaxY(), center.getY() + RADIUS);

		List<Hit> found = new ArrayList<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				for (int y = minY; y <= maxY; y++) {
					pos.set(center.getX() + dx, y, center.getZ() + dz);
					Block block = level.getBlockState(pos).getBlock();
					int rgb = Targets.color(block);
					if (rgb != -1) found.add(new Hit(pos.getX(), pos.getY(), pos.getZ(), rgb));
				}
			}
		}

		// Nearest first, then cap.
		found.sort(Comparator.comparingDouble(h -> center.distSqr(new BlockPos(h.x(), h.y(), h.z()))));
		if (found.size() > MAX_HITS) found = new ArrayList<>(found.subList(0, MAX_HITS));
		hits = List.copyOf(found);
	}
}
