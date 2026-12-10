package com.boxpvp.viewmodel.mixin;

import com.boxpvp.viewmodel.ViewmodelConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

	// Ponto aproximado onde o item fica na tela (a vanilla usa 0.56, -0.52, -0.72).
	// A rotacao e a escala giram em volta desse ponto, pra o item nao "voar" pelo meio da tela.
	private static final float PIVOT_X = 0.56f;
	private static final float PIVOT_Y = -0.52f;
	private static final float PIVOT_Z = -0.72f;

	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
	private void boxpvp$applyViewmodel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
									   float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
									   VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		// O push/pop sempre acontece em par (HEAD / RETURN), assim nunca vaza transformacao pra outra mao.
		matrices.push();

		ViewmodelConfig config = ViewmodelConfig.get();
		if (!config.enabled) {
			return;
		}

		ViewmodelConfig.HandConfig c = hand == Hand.MAIN_HAND ? config.mainHand : config.offHand;

		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float side = arm == Arm.RIGHT ? 1f : -1f;

		// Posicao: X positivo = direita, Y positivo = cima, Z positivo = pra perto da camera.
		// Invertemos X na mao esquerda pra o slider fazer sentido nas duas maos.
		matrices.translate(c.x * side, c.y, c.z);

		float px = PIVOT_X * side;
		matrices.translate(px, PIVOT_Y, PIVOT_Z);
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(c.rotX));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(c.rotY * side));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(c.rotZ * side));
		matrices.scale(c.scale, c.scale, c.scale);
		matrices.translate(-px, -PIVOT_Y, -PIVOT_Z);
	}

	@Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
	private void boxpvp$popViewmodel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
									 float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
									 VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		matrices.pop();
	}
}
