package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.entity.GhoulSlimeEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

/** 食尸鬼原地跳跃；落地和跳跃动画由实体的通用动画状态机驱动。 */
public final class GhoulHopGoal extends Goal {
    private final GhoulSlimeEntity mob;
    private int cooldown;

    public GhoulHopGoal(GhoulSlimeEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override public boolean canUse() { return mob.onGround() && cooldown <= 0; }
    @Override public boolean canContinueToUse() { return true; }
    @Override public void start() { cooldown = 20 + mob.getRandom().nextInt(30); hop(); }
    @Override public void tick() {
        if (--cooldown <= 0 && mob.onGround()) {
            cooldown = 20 + mob.getRandom().nextInt(30);
            hop();
        }
        if (mob.getTarget() != null && mob.distanceToSqr(mob.getTarget()) < 2.6) mob.attemptAttack();
    }

    private void hop() {
        mob.setDeltaMovement(0.0, 0.45, 0.0);
    }
}
