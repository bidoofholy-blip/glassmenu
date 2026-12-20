package dev.glassmenu.mixin;

import dev.glassmenu.render.BlockHighlightRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	/** Frees the GPU buffer used by Block Highlight when the game shuts down. */
	@Inject(method = "close", at = @At("RETURN"))
	private void glassmenu$close(CallbackInfo ci) {
		BlockHighlightRenderer.close();
	}
}
