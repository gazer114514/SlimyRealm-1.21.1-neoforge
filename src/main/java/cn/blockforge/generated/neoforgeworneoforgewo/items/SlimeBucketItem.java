package cn.blockforge.generated.neoforgeworneoforgewo.items;

import cn.blockforge.generated.neoforgeworneoforgewo.GeneratedMod;
import cn.blockforge.generated.neoforgeworneoforgewo.ModEntities;
import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.ForestSlimeBaseEntity;
import cn.blockforge.generated.neoforgeworneoforgewo.entity.OreBugSlimeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 史莱姆桶：用原版空桶右键已驯服的史莱姆或矿石虫史莱姆可将其装入，
 * 再右键方块或空地把史莱姆放出来。桶内保存名字、血量和生物特有的数据。
 */
public class SlimeBucketItem extends Item {
    /** 自定义数据组件里记录被装生物实体类型 id 的键。 */
    public static final String TAG_CAPTURED = "CapturedSlime";

    public SlimeBucketItem(Properties properties) {
        super(properties);
    }

    /** 桶里是否装了史莱姆。 */
    public static boolean isCaptured(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(TAG_CAPTURED);
    }

    /** 旧桶内保存的是字符串，读出来时统一转成当前的实体编号，不改写桶内数据。 */
    private static ResourceLocation capturedTypeId(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(TAG_CAPTURED));
        return id == null ? null : GeneratedMod.resolveLegacyId(id);
    }

    private static ResourceLocation capturedTypeId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(TAG_CAPTURED) ? null : capturedTypeId(data.copyTag());
    }

    /** 桶里装的是否为沙漠史莱姆（或其幼崽），供客户端切换贴图。 */
    public static boolean isDesertCaptured(ItemStack stack) {
        ResourceLocation id = capturedTypeId(stack);
        return ModEntities.DESERT_SLIME.getId().equals(id)
                || ModEntities.DESERT_SLIME_BABY.getId().equals(id);
    }

    public static boolean isSnowCaptured(ItemStack stack) {
        ResourceLocation id = capturedTypeId(stack);
        return ModEntities.SNOW_SLIME.getId().equals(id)
                || ModEntities.SNOW_SLIME_BABY.getId().equals(id)
                || ModEntities.POPSICLE_SLIME.getId().equals(id);
    }

    public static float appleVariant(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(TAG_CAPTURED)) return 0;
        CompoundTag tag = data.copyTag();
        return ModEntities.APPLE_SLIME.getId().equals(capturedTypeId(tag))
                ? 1 + Math.clamp(tag.getInt("AppleColor"), 0, 2) : 0;
    }

    private static boolean canCapture(LivingEntity slime) {
        if (slime instanceof cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity
                || slime instanceof cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity) return true;
        if (!(slime instanceof ForestSlimeBaseEntity base)) return false;
        if (base.isTamed() || base instanceof OreBugSlimeEntity) return true;
        var type = base.getType();
        return type == ModEntities.FOREST_SLIME.get() || type == ModEntities.FOREST_SLIME_BABY.get()
                || type == ModEntities.STUMP_SLIME.get() || type == ModEntities.DESERT_SLIME.get()
                || type == ModEntities.DESERT_SLIME_BABY.get() || type == ModEntities.SWAMP_SLIME.get()
                || type == ModEntities.SWAMP_SLIME_BABY.get() || type == ModEntities.BLOSSOM_SLIME.get()
                || type == ModEntities.SNOW_SLIME.get() || type == ModEntities.SNOW_SLIME_BABY.get()
                || type == ModEntities.POPSICLE_SLIME.get();
    }

    /** 桶里装的是否为矿石虫史莱姆，供客户端切换贴图。 */
    public static boolean isOreBugCaptured(ItemStack stack) {
        return ModEntities.ORE_BUG_SLIME.getId().equals(capturedTypeId(stack));
    }

    /**
     * 处理原版空桶或空的史莱姆桶装入已驯服史莱姆或矿石虫史莱姆。
     * 原版空桶会被替换成史莱姆桶；创造模式不会消耗空桶。
     */
    public static InteractionResult tryCapture(
            ItemStack heldStack, Player player, LivingEntity slime, InteractionHand hand) {
        boolean validEmptyBucket = heldStack.is(Items.BUCKET)
                || (heldStack.is(ModItems.SLIME_BUCKET.get()) && !isCaptured(heldStack));
        if (!validEmptyBucket || !slime.isAlive() || !canCapture(slime)) {
            return InteractionResult.PASS;
        }

        Level level = slime.level();
        if (!level.isClientSide) {
            ItemStack filledBucket = createFilledBucket(slime);
            if (heldStack.is(Items.BUCKET)) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(heldStack, player, filledBucket));
            } else {
                player.setItemInHand(hand, filledBucket);
            }

            BlockPos soundPos = slime.blockPosition();
            slime.discard();
            level.playSound(null, soundPos, SoundEvents.BUCKET_FILL_FISH,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static ItemStack createFilledBucket(LivingEntity slime) {
        CompoundTag tag = new CompoundTag();
        slime.saveWithoutId(tag);

        // 放出位置由玩家本次点击决定；旧 UUID 也不能复用，否则服务器可能拒绝加入世界。
        tag.remove("Pos");
        tag.remove("Motion");
        tag.remove("Rotation");
        tag.remove("UUID");
        tag.putString(TAG_CAPTURED, BuiltInRegistries.ENTITY_TYPE.getKey(slime.getType()).toString());

        ItemStack filledBucket = new ItemStack(ModItems.SLIME_BUCKET.get());
        filledBucket.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return filledBucket;
    }

    /** 兼容直接拿创造栏里的空史莱姆桶右键实体。 */
    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        return tryCapture(stack, player, target, hand);
    }

    /** 点击方块时，在所点表面的相邻方块中心放出史莱姆。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (!isCaptured(stack)) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.FAIL;
        }

        Vec3 spawnPos = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
        if (!level.isClientSide && !release(level, player, context.getHand(), stack, spawnPos)) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 点击空地时，在准星前方放出史莱姆。 */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isCaptured(stack)) {
            return InteractionResultHolder.pass(stack);
        }

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        Vec3 spawnPos;
        if (hit.getType() == HitResult.Type.BLOCK) {
            spawnPos = Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection()));
        } else {
            Vec3 look = player.getLookAngle();
            spawnPos = player.position().add(look.x * 1.5D, 0.1D + look.y * 0.5D, look.z * 1.5D);
        }

        if (!level.isClientSide && !release(level, player, hand, stack, spawnPos)) {
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** 只有实体确实加入世界后才清空桶，避免生成失败却丢失桶内史莱姆。 */
    private static boolean release(
            Level level, Player player, InteractionHand hand, ItemStack stack, Vec3 spawnPos) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }

        CompoundTag tag = customData.copyTag();
        ResourceLocation typeId = capturedTypeId(tag);
        if (typeId == null) {
            return false;
        }
        tag.remove(TAG_CAPTURED);

        Entity created = BuiltInRegistries.ENTITY_TYPE.getOptional(typeId)
                .map(type -> type.create(level))
                .orElse(null);
        if (!(created instanceof LivingEntity slime) || !(slime instanceof ForestSlimeBaseEntity
                || slime instanceof cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity
                || slime instanceof cn.blockforge.generated.neoforgeworneoforgewo.entity.PufferSlimeEntity)) {
            return false;
        }

        slime.load(tag);
        slime.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, player.getYRot(), 0.0F);
        slime.setDeltaMovement(Vec3.ZERO);
        if (slime instanceof cn.blockforge.generated.neoforgeworneoforgewo.entity.AppleSlimeEntity apple) apple.onBucketRelease();
        if (!level.noCollision(slime, slime.getBoundingBox())) return false;
        if (!level.addFreshEntity(slime)) {
            return false;
        }

        level.playSound(null, slime.blockPosition(), SoundEvents.BUCKET_EMPTY_FISH,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
        }
        return true;
    }

    /** 悬浮提示：显示桶里装的是哪种史莱姆。 */
    @Override
    public void appendHoverText(
            ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation id = capturedTypeId(stack);
        if (id != null) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                    .map(EntityType::getDescription)
                    .ifPresent(name -> tooltip.add(name.copy().withStyle(ChatFormatting.GRAY)));
        }
    }
}
