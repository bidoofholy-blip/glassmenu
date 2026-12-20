package dev.glassmenu.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Detached camera that flies around while your real player stands still.
 *
 * Smoothness comes from three things:
 *  1. Movement has momentum: velocity eases toward the wanted speed every tick (no instant starts/stops).
 *  2. The camera position is interpolated between the last two ticks using the render partial tick,
 *     so it moves fluidly at any FPS instead of stepping 20 times a second.
 *  3. Mouse look is eased per rendered frame with a time-based filter, so it feels the same at 60 or 240 FPS.
 */
public final class Freecam extends Module {
	private static final double BASE_SPEED = 0.9;       // blocks per tick
	private static final double SPRINT_MULTIPLIER = 3.0;
	private static final double ACCELERATION = 0.22;    // 0..1, how fast velocity eases toward the target
	private static final double LOOK_SENSITIVITY = 0.15; // same factor vanilla uses
	private static final double LOOK_SMOOTHING = 32.0;  // higher = snappier, lower = floatier

	private double x, y, z;
	private double prevX, prevY, prevZ;
	private double velX, velY, velZ;

	private float targetYaw, targetPitch; // where the mouse says we should look
	private float yaw, pitch;             // eased values actually used by the camera
	private long lastFrameNanos;

	public Freecam() {
		super("Freecam", "Fly a detached camera around");
	}

	@Override
	protected void onEnable() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) return;

		x = prevX = player.getX();
		y = prevY = player.getEyeY();
		z = prevZ = player.getZ();
		velX = velY = velZ = 0;
		yaw = targetYaw = player.getYRot();
		pitch = targetPitch = player.getXRot();
		lastFrameNanos = System.nanoTime();
	}

	@Override
	public void onTick(Minecraft mc) {
		if (!isEnabled()) return;
		if (mc.player == null) {
			setEnabled(false);
			return;
		}

		prevX = x;
		prevY = y;
		prevZ = z;

		double inForward = 0, inStrafe = 0, inUp = 0;
		if (mc.gui.screen() == null) {
			if (mc.options.keyUp.isDown()) inForward += 1;
			if (mc.options.keyDown.isDown()) inForward -= 1;
			if (mc.options.keyRight.isDown()) inStrafe += 1;
			if (mc.options.keyLeft.isDown()) inStrafe -= 1;
			if (mc.options.keyJump.isDown()) inUp += 1;
			if (mc.options.keyShift.isDown()) inUp -= 1;
		}

		double speed = BASE_SPEED * (mc.options.keySprint.isDown() ? SPRINT_MULTIPLIER : 1.0);

		double yawRad = Math.toRadians(targetYaw);
		double pitchRad = Math.toRadians(targetPitch);
		double cosPitch = Math.cos(pitchRad);

		// Forward follows where you look (including up/down); strafe stays level.
		double fx = -Math.sin(yawRad) * cosPitch;
		double fy = -Math.sin(pitchRad);
		double fz = Math.cos(yawRad) * cosPitch;
		double rx = -Math.cos(yawRad);
		double rz = -Math.sin(yawRad);

		double wantX = (fx * inForward + rx * inStrafe) * speed;
		double wantY = (fy * inForward + inUp) * speed;
		double wantZ = (fz * inForward + rz * inStrafe) * speed;

		// Normalise diagonals so holding W+D is not faster than W.
		double len = Math.sqrt(wantX * wantX + wantY * wantY + wantZ * wantZ);
		if (len > speed) {
			double scale = speed / len;
			wantX *= scale;
			wantY *= scale;
			wantZ *= scale;
		}

		velX += (wantX - velX) * ACCELERATION;
		velY += (wantY - velY) * ACCELERATION;
		velZ += (wantZ - velZ) * ACCELERATION;

		x += velX;
		y += velY;
		z += velZ;
	}

	/** Called by EntityMixin with the raw mouse deltas that would normally rotate the player. */
	public void look(double deltaYaw, double deltaPitch) {
		targetYaw += (float) (deltaYaw * LOOK_SENSITIVITY);
		targetPitch = Mth.clamp(targetPitch + (float) (deltaPitch * LOOK_SENSITIVITY), -90.0F, 90.0F);
	}

	/** Called once per rendered frame by CameraMixin before reading the getters below. */
	public void frame() {
		long now = System.nanoTime();
		double dt = Math.min((now - lastFrameNanos) / 1.0e9, 0.1);
		lastFrameNanos = now;

		// Frame-rate independent exponential smoothing.
		float blend = (float) (1.0 - Math.exp(-LOOK_SMOOTHING * dt));
		yaw += (targetYaw - yaw) * blend;
		pitch += (targetPitch - pitch) * blend;
	}

	public double getX(float partialTick) {
		return Mth.lerp(partialTick, prevX, x);
	}

	public double getY(float partialTick) {
		return Mth.lerp(partialTick, prevY, y);
	}

	public double getZ(float partialTick) {
		return Mth.lerp(partialTick, prevZ, z);
	}

	public float getYaw() {
		return yaw;
	}

	public float getPitch() {
		return pitch;
	}
}
