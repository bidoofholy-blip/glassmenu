package dev.glassmenu.mixin;

import dev.glassmenu.module.Freecam;
import dev.glassmenu.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Camera;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setPosition(double x, double y, double z);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	/** Runs after vanilla has aligned the camera with the player; Freecam then overrides it. */
	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void glassmenu$freecam(float partialTick, CallbackInfo ci) {
		Freecam freecam = Modules.FREECAM;
		if (!freecam.isEnabled()) return;

		freecam.frame();
		this.setPosition(freecam.getX(partialTick), freecam.getY(partialTick), freecam.getZ(partialTick));
		this.setRotation(freecam.getYaw(), freecam.getPitch());
		// Detached = your own player model is drawn, like third person.
		this.detached = true;
	}
}
