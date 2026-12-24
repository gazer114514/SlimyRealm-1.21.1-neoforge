package cn.blockforge.generated.neoforgeworneoforgewo.items;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 南瓜龙头物品：物品栏 / 手上 / 戴在头上都用 GeckoLib 渲染 geo 模型（渲染器在 ModClient 注册）。
 *
 * 戴上头的两条路都通了：
 * - 拖进头盔槽：实现 {@link Equipable} 并报告 HEAD 槽，原版才认它是可装备物
 *   （判定链：装备槽 mayPlace → ItemStack#canEquip → LivingEntity#getEquipmentSlotForItem
 *   → Equipable#getEquipmentSlot）。没有这一段时头盔槽直接拒收，怎么点都戴不上；
 * - 对空右键：{@link #use} 里手动把它塞进头盔槽（头上已经有东西时让开，不抢装备）。
 * 右键方块仍然是放置方块，走 BlockItem 自带的 useOn。
 */
public class PumpkinDragonHeadItem extends BlockItem implements GeoItem, Equipable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public PumpkinDragonHeadItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            // 头盔槽被占着：什么都不做，交给别的使用逻辑
            return InteractionResultHolder.pass(held);
        }
        if (!level.isClientSide) {
            player.setItemSlot(EquipmentSlot.HEAD, held.split(1));
            player.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 静态模型：无动画
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
