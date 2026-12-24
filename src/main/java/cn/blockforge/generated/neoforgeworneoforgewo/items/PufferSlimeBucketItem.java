package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/** 两种河豚史莱姆共用桶和贴图，放出时恢复各自的实体类型。 */
public final class PufferSlimeBucketItem extends MobBucketItem {
    public PufferSlimeBucketItem(Properties properties) {
        super(ModEntities.PUFFER_SLIME.get(), Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, properties);
    }

    private static boolean containsJuvenile(ItemStack stack) {
        CustomData data = stack.get(DataComponents.BUCKET_ENTITY_DATA);
        return data != null && data.copyTag().getBoolean("PufferSlimeJuvenile");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (containsJuvenile(stack)) {
            tooltip.add(ModEntities.PUFFER_SLIME_BABY.get().getDescription().copy().withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void checkExtraContent(Player player, Level level, ItemStack stack, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
        if (!tag.getBoolean("PufferSlimeJuvenile")) {
            super.checkExtraContent(player, level, stack, pos);
            return;
        }
        PufferSlimeEntity juvenile = ModEntities.PUFFER_SLIME_BABY.get()
                .spawn(server, stack, player, pos, MobSpawnType.BUCKET, true, false);
        if (juvenile != null) {
            juvenile.loadFromBucketTag(tag);
            juvenile.setFromBucket(true);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
            }
            level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        }
    }
}
