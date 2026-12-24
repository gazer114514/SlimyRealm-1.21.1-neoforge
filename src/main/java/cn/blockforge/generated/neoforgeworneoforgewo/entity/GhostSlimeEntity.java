package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * 幽灵史莱姆：中立、半空漂浮。
 * 血量8 / 防御1 / 伤害按难度 2/3/4；
 * 待机时贴地悬停漫游（离地不超过 4 格）；攻击时不切换动画（只有待机动画，攻击不断），
 * 攻击距离极短。被玩家攻击后才反击（中立）。
 * 掉落：100% 灵魂凝胶 x1-2。生成于灵魂沙峡谷。
 */
public class GhostSlimeEntity extends HoverSlimeBaseEntity {
    // 用户指定：待机动作改用“待机2”（下摆不参与旋转的待机版本）
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.ghost_slime.idle_2");

    public GhostSlimeEntity(EntityType<? extends GhostSlimeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.ARMOR, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override
    protected double difficultyDamage(Difficulty difficulty) {
        return switch (difficulty) {
            case HARD -> 4.0;
            case NORMAL -> 3.0;
            default -> 2.0;
        };
    }

    @Override
    protected boolean hostileToPlayers() {
        return false; // 中立
    }

    @Override
    protected double minHoverAboveGround() {
        return 1.2;
    }

    @Override
    protected double attackReach() {
        return 0.9; // 攻击距离极短
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    // 没有攻击动画：攻击时待机动画继续播，不中断
    @Override
    protected RawAnimation attackAnimation() {
        return null;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.GHOST_SLIME;
    }
}
