package com.boxpvp.viewmodel;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Coisas desenhadas no mundo: vida em cima da cabeca e hitbox com linha grossa. */
public final class WorldVisuals {

	private WorldVisuals() {
	}

	public static void render(WorldRenderContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.player == null || ctx.matrixStack() == null) {
			return;
		}
		ViewmodelConfig cfg = ViewmodelConfig.get();
		if (cfg.hitboxEnabled) {
			renderHitboxes(ctx, mc, cfg);
		}
		if (cfg.healthTag) {
			renderHealthTags(ctx, mc, cfg);
		}
	}

	// ------------------------------------------------------------------
	// Hitbox com espessura configuravel (so visual, nao muda a hitbox real)
	// ------------------------------------------------------------------
	private static void renderHitboxes(WorldRenderContext ctx, MinecraftClient mc, ViewmodelConfig cfg) {
		List<Entity> targets = new ArrayList<>();
		for (Entity e : mc.world.getEntities()) {
			if (e == mc.player) continue;
			if (!cfg.hitboxAll && !(e instanceof PlayerEntity)) continue;
			if (e.squaredDistanceTo(mc.player) > 64 * 64) continue;
			targets.add(e);
		}
		if (targets.isEmpty()) {
			return;
		}

		MatrixStack matrices = ctx.matrixStack();
		Vec3d cam = ctx.camera().getPos();
		float tickDelta = ctx.tickDelta();

		int rgb = Palette.color(cfg.hitboxColor);
		float r = ((rgb >> 16) & 0xFF) / 255f;
		float g = ((rgb >> 8) & 0xFF) / 255f;
		float b = (rgb & 0xFF) / 255f;

		RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
		RenderSystem.lineWidth(cfg.hitboxThickness);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();

		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		buffer.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);

		for (Entity e : targets) {
			double ix = MathHelper.lerp(tickDelta, e.prevX, e.getX());
			double iy = MathHelper.lerp(tickDelta, e.prevY, e.getY());
			double iz = MathHelper.lerp(tickDelta, e.prevZ, e.getZ());
			Box box = e.getBoundingBox().offset(ix - e.getX() - cam.x, iy - e.getY() - cam.y, iz - e.getZ() - cam.z);
			WorldRenderer.drawBox(matrices, buffer, box, r, g, b, 1f);
		}

		Tessellator.getInstance().draw();

		RenderSystem.lineWidth(1.0f);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	// ------------------------------------------------------------------
	// Vida certa do inimigo em cima da cabeca
	// ------------------------------------------------------------------
	private static void renderHealthTags(WorldRenderContext ctx, MinecraftClient mc, ViewmodelConfig cfg) {
		List<LivingEntity> targets = new ArrayList<>();
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity le) || e == mc.player) continue;
			if (e instanceof ArmorStandEntity) continue;
			if (!(e instanceof PlayerEntity) && !cfg.healthTagMobs) continue;
			if (!le.isAlive() || le.isInvisible()) continue;
			if (le.squaredDistanceTo(mc.player) > 48 * 48) continue;
			targets.add(le);
		}
		if (targets.isEmpty()) {
			return;
		}

		MatrixStack matrices = ctx.matrixStack();
		Vec3d cam = ctx.camera().getPos();
		float tickDelta = ctx.tickDelta();
		TextRenderer tr = mc.textRenderer;
		VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

		for (LivingEntity le : targets) {
			double x = MathHelper.lerp(tickDelta, le.prevX, le.getX()) - cam.x;
			double y = MathHelper.lerp(tickDelta, le.prevY, le.getY()) - cam.y + le.getHeight() + 0.8;
			double z = MathHelper.lerp(tickDelta, le.prevZ, le.getZ()) - cam.z;
			double dist = Math.sqrt(x * x + y * y + z * z);

			float health = le.getHealth();
			float percent = MathHelper.clamp(health / Math.max(1f, le.getMaxHealth()), 0f, 1f);
			int color = percent > 0.6f ? 0x55FF55 : percent > 0.3f ? 0xFFFF55 : 0xFF5555;

			String text = "♥ " + format(health);
			float absorption = le.getAbsorptionAmount();
			if (absorption > 0f) {
				text += " +" + format(absorption);
			}

			float scale = 0.025f * Math.max(1f, (float) dist / 12f);

			matrices.push();
			matrices.translate(x, y, z);
			matrices.multiply(ctx.camera().getRotation());
			matrices.scale(-scale, -scale, scale);
			Matrix4f matrix = matrices.peek().getPositionMatrix();
			float width = -tr.getWidth(text) / 2f;
			tr.draw(text, width, 0f, 0xFF000000 | color, false, matrix, consumers,
					TextRenderer.TextLayerType.NORMAL, 0x40000000, LightmapTextureManager.MAX_LIGHT_COORDINATE);
			matrices.pop();
		}

		consumers.draw();
	}

	private static String format(float value) {
		if (Math.abs(value - Math.round(value)) < 0.05f) {
			return String.valueOf(Math.round(value));
		}
		return String.format(Locale.ROOT, "%.1f", value);
	}
}
