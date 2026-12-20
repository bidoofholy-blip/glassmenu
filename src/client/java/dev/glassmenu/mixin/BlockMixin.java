package dev.glassmenu.mixin;

import dev.glassmenu.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(Block.class)
public abstract class BlockMixin {
	/** Xray: ores always draw every face, everything else draws none. */
	@Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
	private static void glassmenu$xray(BlockState state, BlockState neighborState, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (Modules.XRAY.isEnabled()) {
			cir.setReturnValue(Modules.XRAY.shouldRender(state.getBlock()));
		}
	}
}
