package com.knightfall.smp.data;

import com.knightfall.smp.essence.Essence;
import java.util.UUID;

public final class PlayerData {
    public final UUID uuid;
    public String name;
    public Essence essence;
    public int level = 1, energy, kills, deaths, power;

    public PlayerData(UUID uuid, String name, int startEnergy) {
        this.uuid = uuid; this.name = name; this.energy = startEnergy;
    }
}
