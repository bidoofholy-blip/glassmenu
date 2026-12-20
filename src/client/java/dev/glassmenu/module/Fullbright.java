package dev.glassmenu.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Gives the local player a client-side, infinite Night Vision effect. Xray forces this on as well,
 * because culled caves would otherwise be pitch black.
 */
public final class Fullbright extends Module {
	private boolean applied;

	public Fullbright() {
		super("Fullbright", "Maximum brightness everywhere");
	}

	private boolean shouldLight() {
		return isEnabled() || Modules.XRAY.isEnabled();
	}

	@Override
	public void onTick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null) {
			applied = false;
			return;
		}

		if (shouldLight()) {
			if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
				player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false));
				applied = true;
			}
		} else if (applied) {
			player.removeEffect(MobEffects.NIGHT_VISION);
			applied = false;
		}
	}
}
