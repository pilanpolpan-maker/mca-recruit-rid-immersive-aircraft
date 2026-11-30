package com.example.mcaar;

import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@Mod("mcaar")
public class McaAircraftRide {

    private static final String RECRUIT_CLASS = "com.talhanation.recruits.entities.AbstractRecruitEntity";

    public McaAircraftRide(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(McaAircraftRide::onEntityJoin);
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof PathfinderMob mob)) return;
        if (!Reflect.isInstance(mob, RECRUIT_CLASS)) return;

        boolean already = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(w -> w.getGoal() instanceof AircraftBoardGoal);
        if (!already) {
            mob.goalSelector.addGoal(0, new AircraftBoardGoal(mob));
        }
    }
}
