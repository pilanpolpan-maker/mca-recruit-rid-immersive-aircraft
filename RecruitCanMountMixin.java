package com.example.mcaar.mixin;

import com.example.mcaar.Boarding;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Recruits ยอมให้ขึ้นเฉพาะม้า/ยานในรายการขาว: ให้ถือว่าอากาศยานของ Immersive Aircraft ขึ้นได้เสมอ */
@Mixin(targets = "com.talhanation.recruits.entities.AbstractRecruitEntity", remap = false)
public abstract class RecruitCanMountMixin {

    @Inject(method = "canMountEntity(Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void mcaar$aircraft(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Boarding.isAircraft(entity)) {
            cir.setReturnValue(true);
        }
    }
}
