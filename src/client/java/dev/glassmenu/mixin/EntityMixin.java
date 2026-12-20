package dev.glassmenu.mixin;

import dev.glassmenu.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** While Freecam is on, mouse movement steers the camera instead of your player. */
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void glassmenu$freecamLook(double yRot, double xRot, CallbackInfo ci) {
		if (Modules.FREECAM.isEnabled() && (Object) this == Minecraft.getInstance().player) {
			Modules.FREECAM.look(yRot, xRot);
			ci.cancel();
		}
	}
}
