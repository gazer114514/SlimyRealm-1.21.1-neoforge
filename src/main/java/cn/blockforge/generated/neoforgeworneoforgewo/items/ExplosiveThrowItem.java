package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ExplosiveProjectileEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

/**
 * 可投掷的爆炸物（手雷 / 雷管）：
 * - 右键朝视线方向投出，落地或命中实体即爆炸；
 * - 实现 ProjectileItem 并注册发射器行为，可以被发射器发射；
 * - tooltipKey 指向语言文件里的说明文字（手雷 / 雷管各一条）。
 */
public class ExplosiveThrowItem extends Item implements ProjectileItem {
    private final Supplier<EntityType<ExplosiveProjectileEntity>> projectileType;
    private final String tooltipKey;
    private final boolean showDispenserHint;

    public ExplosiveThrowItem(Properties properties, Supplier<EntityType<ExplosiveProjectileEntity>> projectileType,
                              String tooltipKey) {
        this(properties, projectileType, tooltipKey, true);
    }

    public ExplosiveThrowItem(Properties properties, Supplier<EntityType<ExplosiveProjectileEntity>> projectileType,
                              String tooltipKey, boolean showDispenserHint) {
        super(properties);
        this.projectileType = projectileType;
        this.tooltipKey = tooltipKey;
        this.showDispenserHint = showDispenserHint;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        if (showDispenserHint) {
            tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".throwable_common")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ExplosiveProjectileEntity projectile = new ExplosiveProjectileEntity(projectileType.get(), player.getX(), player.getEyeY() - 0.1, player.getZ(), level);
            projectile.setItem(stack);
            projectile.setOwner(player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(projectile);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** 发射器发射时创建的实体。 */
    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        ExplosiveProjectileEntity projectile = new ExplosiveProjectileEntity(projectileType.get(), pos.x(), pos.y(), pos.z(), level);
        projectile.setItem(stack);
        return projectile;
    }
}
