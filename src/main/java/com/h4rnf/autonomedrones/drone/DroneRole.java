package com.h4rnf.autonomedrones.drone;

public enum DroneRole {
    SCOUT(true),
    DEFENDER(true),
    TRANSPORT(true),
    MINER(false),
    BUILDER(false),
    REPAIR(false);

    private final boolean flying;

    DroneRole(boolean flying) {
        this.flying = flying;
    }

    public boolean isFlying() {
        return flying;
    }

    public static DroneRole byName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException | NullPointerException ignored) {
            return SCOUT;
        }
    }
}
