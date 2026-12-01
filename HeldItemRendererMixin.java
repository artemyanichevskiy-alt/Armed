package com.armcontrol.mixin;

import com.armcontrol.ArmControl;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Вид от первого лица: рисуем выдвинутую руку и сдвигаем её. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Invoker("renderArmHoldingItem")
    abstract void armcontrol$renderArm(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                       float equipProgress, float swingProgress, Arm arm);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void armcontrol$render(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                   float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                   VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        ArmControl.State s = ArmControl.of(arm);
        if (!s.visible() || player.isInvisible()) return;

        float out = s.outAt(tickDelta);
        float x = s.xAt(tickDelta), y = s.yAt(tickDelta);

        matrices.push();
        matrices.translate(x * 0.45f, y * 0.35f - (1f - out) * 0.9f, 0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-y * 25f));
        armcontrol$renderArm(matrices, vertexConsumers, light, 0f, swingProgress, arm);
        matrices.pop();
        ci.cancel();
    }
}
