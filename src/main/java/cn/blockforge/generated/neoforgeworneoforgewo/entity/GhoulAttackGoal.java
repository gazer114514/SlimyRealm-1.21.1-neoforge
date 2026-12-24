package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** 食尸鬼的定点远程攻击目标。 */
public final class GhoulAttackGoal extends Goal {
    private final GhoulSlimeEntity mob;
    private final int interval;
    private int attackTime;

    public GhoulAttackGoal(GhoulSlimeEntity mob, int interval) {
        this.mob = mob;
        this.interval = interval;
        setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override public boolean canUse() {
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && mob.hasLineOfSight(target);
    }

    @Override public boolean canContinueToUse() { return canUse(); }
    @Override public void start() { attackTime = 0; }
    @Override public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (--attackTime <= 0) {
            attackTime = interval;
            mob.performRangedAttack(target, 1.0F);
        }
    }
}
