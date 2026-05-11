package com.battlecity.ai;

import com.battlecity.entity.Bullet;
import com.battlecity.entity.Direction;
import com.battlecity.entity.EnemyTank;
import com.battlecity.entity.PlayerTank;
import com.battlecity.map.Level;

import java.util.Random;

public class EnemyAI {
    private enum AIState { MOVING, TURNING }

    private AIState state = AIState.MOVING;
    private long moveTimer = 0;
    private long moveDuration;
    private final Random rng = new Random();

    // Longer move times = dumber, more predictable
    private static final long MIN_MOVE_MS = 3000;
    private static final long MAX_MOVE_MS = 7000;

    // 50% chance to skip a shot even when cooldown is ready
    private static final float SHOOT_CHANCE = 0.4f;

    public EnemyAI() {
        moveDuration = randomMoveDuration();
    }

    public Bullet update(EnemyTank tank, Level level, PlayerTank player, long deltaMs) {
        if (!tank.alive) return null;

        moveTimer += deltaMs;

        if (state == AIState.MOVING) {
            boolean blocked = !tryMove(tank, level);
            if (blocked) {
                // When blocked, pick a random direction (possibly same one again — dumb)
                pickRandomDirection(tank);
                state = AIState.TURNING;
                moveTimer = 0;
                moveDuration = randomMoveDuration();
            } else if (moveTimer >= moveDuration) {
                // Randomly decide to turn or keep going
                if (rng.nextBoolean()) {
                    pickRandomDirection(tank);
                }
                state = AIState.TURNING;
                moveTimer = 0;
                moveDuration = randomMoveDuration();
            }
        } else {
            if (moveTimer >= 400) {
                state = AIState.MOVING;
                moveTimer = 0;
            }
        }

        // Only shoot with SHOOT_CHANCE probability
        if (rng.nextFloat() < SHOOT_CHANCE) {
            return tank.shoot();
        }
        return null;
    }

    private boolean tryMove(EnemyTank tank, Level level) {
        float prevX = tank.x;
        float prevY = tank.y;
        tank.move(tank.direction, level);
        return tank.x != prevX || tank.y != prevY;
    }

    private void pickRandomDirection(EnemyTank tank) {
        Direction[] dirs = Direction.values();
        tank.direction = dirs[rng.nextInt(dirs.length)];
    }

    private long randomMoveDuration() {
        return MIN_MOVE_MS + (long)(rng.nextFloat() * (MAX_MOVE_MS - MIN_MOVE_MS));
    }
}
