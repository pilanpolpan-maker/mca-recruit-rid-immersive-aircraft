package com.example.mcaar;

import java.util.List;

import net.minecraft.world.entity.Entity;

/** ตัวช่วยขึ้นอากาศยานของ Immersive Aircraft (และมอดเสริมที่สืบจาก VehicleEntity) */
public final class Boarding {
    public static final String AIRCRAFT = "immersive_aircraft.entity.VehicleEntity";

    private Boarding() {}

    public static boolean isAircraft(Entity e) {
        return Reflect.isInstance(e, AIRCRAFT);
    }

    public static int seats(Entity vehicle) {
        Object o = Reflect.call(vehicle, "getPassengerSpace");
        return o instanceof Number n ? n.intValue() : 0;
    }

    public static boolean hasRoom(Entity vehicle) {
        return vehicle.getPassengers().size() < seats(vehicle);
    }

    /**
     * ลองขึ้นแบบปกติก่อน (Immersive Aircraft จะให้ตัวที่ไม่ใช่ผู้เล่นนั่งที่นั่งที่ 2 เป็นต้นไป)
     * ถ้าไม่ผ่านแต่เครื่องยังมีที่ว่าง จึงบังคับขึ้น (ข้ามการเช็กเงื่อนไขของ canRide / canAddPassenger)
     */
    public static boolean board(Entity rider, Entity vehicle) {
        if (rider.getVehicle() == vehicle) return true;
        if (!hasRoom(vehicle)) return false;
        if (rider.startRiding(vehicle, false)) return true;
        return rider.startRiding(vehicle, true);
    }

    /** อากาศยานที่ยังมีที่ว่างและอยู่ใกล้ผู้เล่น (ภายใน 10 บล็อก) ใกล้ตัว from ที่สุด */
    public static Entity nearestAircraft(Entity around, Entity from) {
        List<Entity> list = around.level().getEntities(around, around.getBoundingBox().inflate(10.0), Boarding::isAircraft);
        Entity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : list) {
            if (!hasRoom(e)) continue;
            double d = e.distanceToSqr(from);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }
}
