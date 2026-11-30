package com.example.mcaar;

import java.util.EnumSet;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * recruit ที่ถูกสั่ง Mount กับอากาศยานของ Immersive Aircraft: วาปไปที่เครื่องแล้วบังคับขึ้นนั่ง
 * (ที่นั่งที่ 2 เป็นต้นไปตามที่ Immersive Aircraft จัดให้) ส่วนพาหนะชนิดอื่นปล่อยให้ Recruits ทำเอง
 */
public class AircraftBoardGoal extends Goal {

    private final PathfinderMob mob;
    private Entity target;
    private int cooldown;

    public AircraftBoardGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        if (mob.getVehicle() != null) return false;
        if (!Boolean.TRUE.equals(Reflect.call(mob, "getShouldMount"))) return false;
        Object uuid = Reflect.call(mob, "getMountUUID");
        if (!(uuid instanceof UUID id) || !(mob.level() instanceof ServerLevel level)) return false;
        Entity e = level.getEntity(id);
        if (e == null || !Boarding.isAircraft(e)) return false;
        target = e;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        cooldown = 10;
        if (target == null) return;
        if (mob.distanceToSqr(target) > 4.0) {
            mob.getNavigation().stop();
            mob.moveTo(target.getX(), target.getY(), target.getZ(), mob.getYRot(), mob.getXRot());
        }
        if (Boarding.board(mob, target)) {
            Reflect.call(mob, "setShouldMount", false);
        }
    }
}
