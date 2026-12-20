package dev.glassmenu.module;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The blocks Xray reveals and Block Highlight outlines, with their highlight colours (ARGB-less RGB ints). */
public final class Targets {
	private static final Map<Block, Integer> COLORS = new IdentityHashMap<>();

	static {
		put(0x6B6B6B, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
		put(0xD8AF93, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
		put(0xFF8A3D, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE);
		put(0xFFD93D, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE);
		put(0xFF3B30, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
		put(0x3A6BFF, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
		put(0x32E6FF, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
		put(0x34C759, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
		put(0xF2EDE4, Blocks.NETHER_QUARTZ_ORE);
		put(0xB5651D, Blocks.ANCIENT_DEBRIS);
	}

	private Targets() {}

	private static void put(int rgb, Block... blocks) {
		for (Block b : blocks) COLORS.put(b, rgb);
	}

	public static boolean contains(Block block) {
		return COLORS.containsKey(block);
	}

	/** RGB colour (0xRRGGBB) for a target block, or -1 if it is not a target. */
	public static int color(Block block) {
		Integer c = COLORS.get(block);
		return c == null ? -1 : c;
	}
}
