package com.example.mcaar.mixin;

import com.example.mcaar.Boarding;
import com.example.mcaar.Reflect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ปุ่ม "ride" (คำสั่ง ridehorse) ของ MCA ให้ชาวบ้านขึ้นได้เฉพาะม้าที่ใส่อาน/เรือ/อูฐ และจำกัดที่นั่ง 1 หรือ 2
 * แอดออนนี้ให้ MCA มองอากาศยานของ Immersive Aircraft (รวมมอดเสริม) เป็นพาหนะที่นั่งได้:
 *  - ผู้เล่นนั่งอยู่ในเครื่อง: ชาวบ้านขึ้นนั่งตามจำนวนที่นั่งจริง
 *  - ผู้เล่นยืนอยู่ใกล้เครื่อง (ภายใน 10 บล็อก): ชาวบ้านขึ้นเครื่องที่ใกล้ที่สุดที่ยังมีที่ว่าง
 * ขึ้นแบบปกติก่อน ถ้าไม่ได้และยังมีที่ว่างจะบังคับขึ้น กรณีอื่นทั้งหมดใช้โค้ดเดิมของ MCA
 */
@Mixin(targets = "net.conczin.mca.entity.interaction.VillagerCommandHandler", remap = false)
public abstract class VillagerRideAircraftMixin {

    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;Ljava/lang/String;)Z",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void mcaar$rideAircraft(ServerPlayer player, String command,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (command == null || !"ridehorse".equals(command.split("\\.", 2)[0])) return;

        Object holder = Reflect.field(this, "entity");
        if (!(holder instanceof Mob villager)) return;

        // ถ้าชาวบ้านนั่งพาหนะอยู่แล้ว ให้โค้ดเดิมของ MCA จัดการ (สลับลง)
        if (villager.isPassenger()) return;

        Entity vehicle = player.getVehicle();
        Entity target;
        if (vehicle != null) {
            if (!Boarding.isAircraft(vehicle)) return; // นั่งม้า/เรืออยู่: ใช้โค้ดเดิม
            target = vehicle;
        } else {
            target = Boarding.nearestAircraft(player, villager);
        }
        if (target == null) return;

        if (Boarding.board(villager, target)) {
            Reflect.call(villager, "sendChatMessage", player, "interaction.ridehorse.success", new Object[0]);
            cir.setReturnValue(true);
        }
    }
}
