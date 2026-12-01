package com.armcontrol.mixin;

import com.armcontrol.ArmControl;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Вид от третьего лица: поднимаем руки модели игрока. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void armcontrol$angles(LivingEntity entity, float f, float g, float h, float i, float j, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity != mc.player) return;
        PlayerEntityModel<?> m = (PlayerEntityModel<?>) (Object) this;
        float pt = mc.getTickDelta();
        armcontrol$apply(m.leftArm, ArmControl.LEFT, -1f, pt);
        armcontrol$apply(m.rightArm, ArmControl.RIGHT, 1f, pt);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightSleeve.copyTransform(m.rightArm);
    }

    private static void armcontrol$apply(ModelPart part, ArmControl.State s, float side, float pt) {
        float out = s.outAt(pt);
        if (out < 0.001f) return;
        float x = s.xAt(pt), y = s.yAt(pt);
        part.pitch = MathHelper.lerp(out, part.pitch, -1.45f - y * 1.1f);
        part.yaw = MathHelper.lerp(out, part.yaw, x * 0.9f);
        part.roll = MathHelper.lerp(out, part.roll, side * 0.05f);
    }
}
