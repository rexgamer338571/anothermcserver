package dev.ng5m.anothermcserver.entity.player;

import dev.ng5m.anothermcserver.Identity;
import dev.ng5m.anothermcserver.MinecraftConnection;
import dev.ng5m.anothermcserver.entity.Entity;
import lombok.Getter;
import lombok.Setter;

public class Player extends Entity {

    @Getter
    private final Identity identity;

    @Getter
    @Setter
    private MinecraftConnection connection;

    public Player(Identity identity) {
        this.identity = identity;
    }

}
