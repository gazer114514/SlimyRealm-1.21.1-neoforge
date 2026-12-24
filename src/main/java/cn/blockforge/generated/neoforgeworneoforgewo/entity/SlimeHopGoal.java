package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * 史莱姆式跳跃移动：不走路，隔几秒朝目标（或随机方向）弹跳一次。
 * 有目标时跳得更快更远，靠近后发动攻击。睡觉时不跳。
 */
public class SlimeHopGoal extends Goal {
    private final ForestSlimeBaseEntity mob;
    private final double hopPower;
    private final double jumpPower;
    private int cooldown;
    private int launchDelay;
    private boolean preparingHop;

    public SlimeHopGoal(ForestSlimeBaseEntity mob, double hopPower, double jumpPower) {
        this.mob = mob;
        this.hopPower = hopPower;
        this.jumpPower = jumpPower;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return !mob.isSleeping() && mob.onGround() && this.cooldown <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.isSleeping();
    }

    @Override
    public void start() {
        this.cooldown = randomCooldown();
        prepareHop();
    }

    @Override
    public void stop() {
        // 睡眠或繁殖打断后，Goal 不再 tick；清空冷却以便再次启动。
        this.cooldown = 0;
        if (this.preparingHop) {
            this.preparingHop = false;
            mob.cancelJumpAnimation();
        }
    }

    @Override
    public void tick() {
        if (this.preparingHop) {
            if (--this.launchDelay <= 0) {
                this.preparingHop = false;
                if (mob.onGround()) {
                    launchHop();
                } else {
                    mob.cancelJumpAnimation();
                }
            }
        } else if (--this.cooldown <= 0 && mob.onGround()) {
            this.cooldown = randomCooldown();
            prepareHop();
        }

        LivingEntity target = mob.getTarget();
        if (target != null && target.isAlive() && mob.distanceToSqr(target) < 2.6) {
            mob.attemptAttack();
        }
    }

    private int randomCooldown() {
        return mob.getRandom().nextInt(20, 60);
    }

    /** 先同步并播放蓄力段；没有蓄力段的史莱姆会在同一 tick 起跳。 */
    private void prepareHop() {
        mob.beginJumpAnimation();
        this.launchDelay = mob.getJumpAnticipationTicks();
        if (this.launchDelay > 0) {
            this.preparingHop = true;
        } else {
            launchHop();
        }
    }

    private void launchHop() {
        double dx;
        double dz;
        LivingEntity target = mob.getTarget();
        if (target != null && target.isAlive()) {
            dx = target.getX() - mob.getX();
            dz = target.getZ() - mob.getZ();
        } else {
            double angle = mob.getRandom().nextDouble() * (Mth.PI * 2.0F);
            dx = Math.cos(angle);
            dz = Math.sin(angle);
        }
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4) {
            mob.cancelJumpAnimation();
            return;
        }
        dx /= len;
        dz /= len;
        mob.setDeltaMovement(dx * hopPower, jumpPower, dz * hopPower);
        float yaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
        mob.setYRot(yaw);
        mob.yRotO = yaw;
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.setXRot(0.0F);
        mob.onHopLaunched(target);
    }
}
