package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 天使契约：
 * - 右手（主手）手持天使契约、左手（副手）手持"绑定了生物的契约石板"，右键解除石板与生物的绑定；
 * - 生物在外面或已死亡时直接解绑，在石板里则先放出来再解绑；
 * - 成功解绑后消耗一份天使契约，并给玩家一份瞬间治疗。
 */
public class AngelContractItem extends Item {
    public AngelContractItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + GeneratedMod.MOD_ID + ".angel_contract")
                .withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            // 一切判定交给服务端，成功/失败都会用快捷栏消息告知玩家
            return InteractionResultHolder.success(stack);
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        ItemStack slate = player.getOffhandItem();
        if (!(slate.getItem() instanceof ContractSlateItem)) {
            tell(player, "no_slate", "");
            return InteractionResultHolder.fail(stack);
        }
        ContractData data = slate.get(ModDataComponents.CONTRACT.get());
        if (data == null) {
            tell(player, "unbound", "");
            return InteractionResultHolder.fail(stack);
        }
        // 石板里的生物：先放出来（放出的同时解除绑定）；在外面/已死亡的：不放出
        if (data.stored()) {
            Entity released = ContractSlateItem.release(slate, player, data);
            if (released == null) {
                return InteractionResultHolder.fail(stack);
            }
            if (released instanceof Mob mob) {
                ContractSlateItem.removeContractTag(mob);
            }
        } else if (data.savedEntity().isEmpty() && player.level() instanceof ServerLevel serverLevel) {
            // 在外面：能找到就顺手摘掉契约标签（未加载区域找不到，只能等下次它进石板再处理）
            Entity target = ContractSlateItem.findBoundEntity(serverLevel, data);
            if (target instanceof Mob mob) {
                ContractSlateItem.removeContractTag(mob);
            }
        }
        // 解除绑定后消耗一份契约，并给玩家瞬间治疗
        ContractSlateItem.clearContract(slate);
        stack.shrink(1);
        player.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 0));
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6F, 1.6F);
        }
        tell(player, "done", data.name());
        return InteractionResultHolder.success(stack);
    }

    private static void tell(Player player, String key, String... args) {
        player.displayClientMessage(
                Component.translatable("msg." + GeneratedMod.MOD_ID + ".angel_contract." + key, (Object[]) args), true);
    }
}
