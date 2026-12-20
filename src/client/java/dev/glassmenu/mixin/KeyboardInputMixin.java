package dev.glassmenu.mixin;

import dev.glassmenu.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
	/** While Freecam is on, WASD/jump/sneak move the camera, so the real player gets no input. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void glassmenu$freezePlayer(CallbackInfo ci) {
		if (Modules.FREECAM.isEnabled()) {
			this.keyPresses = new Input(false, false, false, false, false, false, false);
			this.moveVector = Vec2.ZERO;
		}
	}
}
