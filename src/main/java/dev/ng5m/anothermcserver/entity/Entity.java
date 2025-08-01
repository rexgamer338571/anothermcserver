package dev.ng5m.anothermcserver.entity;

import dev.ng5m.anothermcserver.Tickable;
import lombok.Getter;

public class Entity implements Tickable {

    @Getter
    private int age = 0;

    @Override
    public void tick() {
        age++;
    }
}
