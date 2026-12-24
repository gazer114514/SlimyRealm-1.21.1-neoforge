package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * 极光史莱姆：敌对、半空漂浮的触手史莱姆。
 * 血量16 / 防御10 / 伤害按难度 3/4/5；
 * 待机时贴地 2.4~4 格高度悬停漫游；攻击时漂到目标头顶上方 1 格，
 * 播攻击动画（0.9 秒）砸击位于自己下方的实体。
 * 掉落：100% 极光凝胶 x3-5。生成于雪山 / 冰原系生物群系。
 */
public class AuroraSlimeEntity extends HoverSlimeBaseEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.aurora_slime.idle");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.aurora_slime.attack");

    public AuroraSlimeEntity(EntityType<? extends AuroraSlimeEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 16.0)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 10.0)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.0)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 4.0)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 24.0)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected double difficultyDamage(Difficulty difficulty) {
        return switch (difficulty) {
            case HARD -> 5.0;
            case NORMAL -> 4.0;
            default -> 3.0;
        };
    }

    @Override
    protected double minHoverAboveGround() {
        return 2.4; // 模型下垂触手约 2.1 格，留出余量不插地
    }

    @Override
    protected double attackReach() {
        return 1.3;
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    @Override
    protected RawAnimation attackAnimation() {
        return ATTACK;
    }

    @Override
    protected int attackAnimTicks() {
        return 18; // animation.aurora_slime.attack 长 0.9 秒
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.AURORA_SLIME;
    }
}
