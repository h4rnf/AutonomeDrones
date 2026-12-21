package com.h4rnf.autonomedrones.drone;

public enum DroneTask {
    FOLLOW,
    STAY,
    SCOUT,
    GUARD,
    MINE,
    TRANSPORT,
    BUILD,
    REPAIR;

    public static DroneTask byId(int id) {
        DroneTask[] values = values();
        return id >= 0 && id < values.length ? values[id] : FOLLOW;
    }
}
