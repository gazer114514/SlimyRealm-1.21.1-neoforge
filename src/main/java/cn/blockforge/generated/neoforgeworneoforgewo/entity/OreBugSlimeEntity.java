package cn.blockforge.generated.neoforgeworneoforgewo.entity;

import cn.blockforge.generated.neoforgeworneoforgewo.ModItems;
import cn.blockforge.generated.neoforgeworneoforgewo.ModLoot;
import software.bernie.geckolib.animation.RawAnimation;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * 矿石虫史莱姆：y&lt;10 洞穴里的友好啃矿史莱姆。
 * 血量35 / 防御15，不攻击任何生物；受击缩壳，30 秒无伤后恢复。
 * 无水晶形态会爬到附近矿石（挖掘等级不超过铁镐）上啃食 10 秒：
 * 期间缩壳并冒出挖掘粒子，结束后把 1 个该矿石掉落物收进体内物品栏，
 * 被啃矿石有 1/4 概率消失，本体转为有水晶形态并进入 600 秒冷却。
 * 有水晶形态用镐子右键：变回无水晶，并掉落 1 个矿石凝胶和体内全部物品。
 * 掉落：100% 矿石凝胶 x1-3、20% 深板岩圆石、20% 紫水晶碎片 x1-3、20% 粗金、20% 粗铁，外加体内物品。
 */
public class OreBugSlimeEntity extends ForestSlimeBaseEntity {
    private static final RawAnimation IDLE =
            RawAnimation.begin().thenLoop("animation.stump_slime.idle");
    private static final RawAnimation CRAWL =
            RawAnimation.begin().thenLoop("animation.stump_slime.crawl");
    private static final RawAnimation RETRACT =
            RawAnimation.begin().thenPlayAndHold("animation.stump_slime.retract");
    private static final RawAnimation RECOVER =
            RawAnimation.begin().thenPlay("animation.stump_slime.recover");
    /** 受击后需保持 30 秒（600 tick）不受伤才从壳里出来（与树桩史莱姆一致） */
    private static final long RETRACT_RELEASE_TICKS = 600L;
    /** animation.stump_slime.recover 长 1.6 秒 ≈ 32 tick，只在客户端播 */
    private static final int RECOVER_ANIM_TICKS = 32;
    /** 一次啃食 10 秒 = 200 tick */
    private static final int GNAW_TICKS = 200;
    /** 啃食冷却 600 秒 = 12000 tick */
    private static final int GNAW_COOLDOWN_TICKS = 12000;
    /** 找矿石的水平搜索半径（格） */
    private static final int ORE_SEARCH_RADIUS = 10;
    /** 爬上矿石的尝试上限（400 tick ≈ 20 秒），超时先放弃，等下一轮 */
    private static final int GNAW_APPROACH_TIMEOUT_TICKS = 400;
    /** 先努力爬 5 秒；实在爬不上去（矿嵌在墙里）才允许贴着侧面啃 */
    private static final int CLIMB_TRY_TICKS = 100;
    /** 体内物品栏槽位数 */
    private static final int INVENTORY_SIZE = 9;

    private static final EntityDataAccessor<Boolean> RETRACTED =
            SynchedEntityData.defineId(OreBugSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_CRYSTAL =
            SynchedEntityData.defineId(OreBugSlimeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GNAWING =
            SynchedEntityData.defineId(OreBugSlimeEntity.class, EntityDataSerializers.BOOLEAN);

    private final List<ItemStack> inventory = new ArrayList<>();
    private long lastDamagedGameTime = Long.MIN_VALUE / 2;
    /** 客户端：恢复动画剩余 tick，>0 时优先播 RECOVER */
    private int recoveryAnimationTicks;
    /** 客户端：上一客户端 tick 的缩壳标记，用来捕捉出壳瞬间 */
    private boolean wasRetractedClient;
    /** 服务端啃食状态 */
    private int gnawTicks;
    private int gnawCooldownTicks;
    private BlockPos gnawOrePos = BlockPos.ZERO;

    public OreBugSlimeEntity(EntityType<? extends OreBugSlimeEntity> type, Level level) {
        super(type, level);
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            inventory.add(ItemStack.EMPTY);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 35.0)
                .add(Attributes.ARMOR, 15.0)
                .add(Attributes.MOVEMENT_SPEED, 0.16)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.FOLLOW_RANGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RETRACTED, false);
        builder.define(HAS_CRYSTAL, false);
        builder.define(GNAWING, false);
    }

    public boolean hasCrystal() {
        return entityData.get(HAS_CRYSTAL);
    }

    private void setHasCrystal(boolean value) {
        entityData.set(HAS_CRYSTAL, value);
    }

    public boolean isGnawing() {
        return entityData.get(GNAWING);
    }

    public boolean isRetracted() {
        return entityData.get(RETRACTED);
    }

    private void setRetracted(boolean value) {
        entityData.set(RETRACTED, value);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Retracted", isRetracted());
        tag.putBoolean("HasCrystal", hasCrystal());
        tag.putLong("LastDamaged", lastDamagedGameTime);
        tag.putInt("GnawCooldown", gnawCooldownTicks);
        ListTag items = new ListTag();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.get(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                stack.save(level().registryAccess(), itemTag);
                items.add(itemTag);
            }
        }
        tag.put("Items", items);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Retracted")) {
            setRetracted(tag.getBoolean("Retracted"));
        }
        if (tag.contains("HasCrystal")) {
            setHasCrystal(tag.getBoolean("HasCrystal"));
        }
        if (tag.contains("LastDamaged")) {
            lastDamagedGameTime = tag.getLong("LastDamaged");
        }
        if (tag.contains("GnawCooldown")) {
            gnawCooldownTicks = tag.getInt("GnawCooldown");
        }
        for (int i = 0; i < inventory.size(); i++) {
            inventory.set(i, ItemStack.EMPTY);
        }
        ListTag items = tag.getList("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            int slot = itemTag.getByte("Slot") & 0xFF;
            if (slot < inventory.size()) {
                inventory.set(slot, ItemStack.parseOptional(level().registryAccess(), itemTag));
            }
        }
    }

    /** 把 1 个掉落物收进体内物品栏；装不下就当场掉在地上 */
    private void storeItem(ItemStack stack) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack current = inventory.get(i);
            if (current.isEmpty()) {
                inventory.set(i, stack);
                return;
            }
            if (current.is(stack.getItem()) && current.getCount() < current.getMaxStackSize()) {
                current.grow(1);
                return;
            }
        }
        spawnAtLocation(stack);
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!level().isClientSide) {
            // 死亡时把体内储存的矿石掉落物全部吐出来
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.get(i);
                if (!stack.isEmpty()) {
                    spawnAtLocation(stack);
                    inventory.set(i, ItemStack.EMPTY);
                }
            }
        }
        super.die(source);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new RandomStrollGoal(this, 0.6));
        goalSelector.addGoal(4, new GnawGoal());
        // 友好生物：不反击、不攻击
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide) {
            lastDamagedGameTime = level().getGameTime();
            if (!isGnawing()) {
                setRetracted(true);
            }
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep() {
        if (!isGnawing()) {
            setRetracted(level().getGameTime() - lastDamagedGameTime < RETRACT_RELEASE_TICKS);
        }
        setSleeping(false);
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            tickClientAnimations();
            return;
        }
        if (gnawCooldownTicks > 0) {
            gnawCooldownTicks--;
        }
        if (isGnawing()) {
            ServerLevel serverLevel = (ServerLevel) level();
            BlockState oreState = serverLevel.getBlockState(gnawOrePos);
            if (!isGrazableOre(oreState)) {
                // 矿石被玩家挖掉 / 被爆炸破坏：啃食中止，不进入有水晶形态
                setGnawingSync(false);
                gnawTicks = 0;
                return;
            }
            // 挖掘粒子：矿石表面与脚下各冒一撮
            net.minecraft.core.particles.BlockParticleOption particles =
                    new net.minecraft.core.particles.BlockParticleOption(
                            net.minecraft.core.particles.ParticleTypes.BLOCK, oreState);
            serverLevel.sendParticles(particles, gnawOrePos.getX() + 0.5, gnawOrePos.getY() + 0.5,
                    gnawOrePos.getZ() + 0.5, 3, 0.25, 0.25, 0.25, 0.0);
            serverLevel.sendParticles(particles, getX(), getY() + 0.05, getZ(), 2, 0.2, 0.02, 0.2, 0.0);
            setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            getNavigation().stop();
            // 啃食期间身体一直朝着矿石，站在矿面上时把位置钉在这一格，别慢慢滑下去
            getLookControl().setLookAt(gnawOrePos.getX() + 0.5, gnawOrePos.getY() + 0.5,
                    gnawOrePos.getZ() + 0.5, 90.0F, 90.0F);
            if (blockPosition().equals(gnawOrePos.above())) {
                setPos(gnawOrePos.getX() + 0.5, gnawOrePos.getY() + 1.0, gnawOrePos.getZ() + 0.5);
            }
            if (--gnawTicks <= 0) {
                finishGnaw();
            }
        } else if (isRetracted()) {
            // 缩在壳里：不走路、不被推着滑动（与树桩史莱姆一致）
            setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            getNavigation().stop();
        }
    }

    private void tickClientAnimations() {
        boolean retracted = isRetracted();
        if (retracted != wasRetractedClient) {
            resetMainAnimation();
            if (wasRetractedClient) {
                recoveryAnimationTicks = RECOVER_ANIM_TICKS;
            }
            wasRetractedClient = retracted;
        }
        if (recoveryAnimationTicks > 0) {
            recoveryAnimationTicks--;
        }
    }

    /** 挖掘等级不超过铁镐的矿石（含紫水晶簇）；远古残骸这类要钻石镐的不在内 */
    private static boolean isGrazableOre(BlockState state) {
        if (state.is(BlockTags.INCORRECT_FOR_IRON_TOOL)) {
            return false;
        }
        return state.is(Tags.Blocks.ORES) || state.is(Blocks.AMETHYST_CLUSTER);
    }

    private void finishGnaw() {
        setGnawingSync(false);
        gnawTicks = 0;
        ServerLevel serverLevel = (ServerLevel) level();
        BlockState oreState = serverLevel.getBlockState(gnawOrePos);
        List<ItemStack> drops = Block.getDrops(oreState, serverLevel, gnawOrePos, null);
        if (!drops.isEmpty()) {
            ItemStack picked = drops.get(serverLevel.getRandom().nextInt(drops.size())).copy();
            picked.setCount(1);
            storeItem(picked);
        }
        if (serverLevel.getRandom().nextFloat() < 0.25F) {
            serverLevel.destroyBlock(gnawOrePos, false, this);
        }
        setHasCrystal(true);
        gnawCooldownTicks = GNAW_COOLDOWN_TICKS;
    }

    private void setGnawingSync(boolean value) {
        entityData.set(GNAWING, value);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof PickaxeItem && hasCrystal()) {
            if (!level().isClientSide) {
                spawnAtLocation(new ItemStack(ModItems.ORE_GEL.get(), 1));
                for (int i = 0; i < inventory.size(); i++) {
                    ItemStack stored = inventory.get(i);
                    if (!stored.isEmpty()) {
                        spawnAtLocation(stored);
                        inventory.set(i, ItemStack.EMPTY);
                    }
                }
                setHasCrystal(false);
                level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0F, 1.0F);
                if (!player.getAbilities().instabuild) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                            ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** 啃食目标：无水晶且冷却结束时，找最近的合格矿石，爬到它顶上（至少让碰撞箱贴上矿石）再啃 10 秒 */
    private final class GnawGoal extends Goal {
        private BlockPos orePos;
        /** 已经尝试了多少 tick（超过上限就放弃这轮，避免对着一块爬不上去的矿石干站着） */
        private int attemptTicks;
        /** 重新寻路的间隔 */
        private int repathIn;

        GnawGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !hasCrystal() && !isGnawing() && !isRetracted()
                    && gnawCooldownTicks <= 0 && findOre();
        }

        @Override
        public boolean canContinueToUse() {
            return !isGnawing() && orePos != null && attemptTicks <= GNAW_APPROACH_TIMEOUT_TICKS;
        }

        private boolean findOre() {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            int r = ORE_SEARCH_RADIUS;
            for (int x = -r; x <= r; x++) {
                for (int y = -6; y <= 6; y++) {
                    for (int z = -r; z <= r; z++) {
                        cursor.set(blockPosition().getX() + x, blockPosition().getY() + y,
                                blockPosition().getZ() + z);
                        if (!isGrazableOre(level().getBlockState(cursor))) {
                            continue;
                        }
                        BlockState above = level().getBlockState(cursor.above());
                        // 矿石顶上必须能站住：空气或水都可以
                        if (!above.isAir() && above.getFluidState().isEmpty()) {
                            continue;
                        }
                        double dist = cursor.distSqr(blockPosition());
                        if (dist < bestDist) {
                            bestDist = dist;
                            best = cursor.immutable();
                        }
                    }
                }
            }
            if (best == null) {
                return false;
            }
            orePos = best;
            return true;
        }

        @Override
        public void start() {
            attemptTicks = 0;
            repathIn = 0;
            moveToOreTop();
        }

        /** 导航目标就是"矿石顶面那一格"，让它真爬上去而不是停在旁边 */
        private void moveToOreTop() {
            getNavigation().moveTo(orePos.getX() + 0.5, orePos.getY() + 1, orePos.getZ() + 0.5, 0.9);
        }

        @Override
        public void tick() {
            if (isGnawing()) {
                return;
            }
            attemptTicks++;
            getLookControl().setLookAt(orePos.getX() + 0.5, orePos.getY() + 0.5, orePos.getZ() + 0.5,
                    30.0F, 30.0F);
            if (standingOnOre()) {
                // 已经趴在矿石顶上：坐正到矿面中心，开始啃食
                snapToOreTop();
                beginGnawing();
                return;
            }
            if (touchingOre() && attemptTicks > CLIMB_TRY_TICKS) {
                // 贴着矿面却怎么都爬不上去（比如嵌在墙里的矿）：
                // 至少碰撞箱碰到矿石了，就地啃
                beginGnawing();
                return;
            }
            if (!tryClimbOntoOre() && --repathIn <= 0) {
                // 到不了顶面时先自己跳一下；没跳成再重新寻路，避免导航停一次就干站着
                repathIn = 30 + random.nextInt(20);
                moveToOreTop();
            }
        }

        /** 碰撞箱（留 0.06 容差）是否已经和矿石方块相交 */
        private boolean touchingOre() {
            return getBoundingBox().intersects(new net.minecraft.world.phys.AABB(orePos).inflate(0.06));
        }

        /** 是否站在矿石顶面上：脚底贴着矿面、水平还在这一格内 */
        private boolean standingOnOre() {
            double feetAboveOre = orePos.getY() + 1.0 - getBoundingBox().minY;
            double horiz = Math.hypot(orePos.getX() + 0.5 - getX(), orePos.getZ() + 0.5 - getZ());
            return Math.abs(feetAboveOre) < 0.25 && horiz < 0.7 && onGround();
        }

        /** 差一格爬不上去时，给它一个朝矿石的跳跃助力（相当于自己蹦上矿面） */
        private boolean tryClimbOntoOre() {
            if (!onGround()) {
                return false;
            }
            double upNeeded = orePos.getY() + 1.0 - getY();
            double horiz = Math.hypot(orePos.getX() + 0.5 - getX(), orePos.getZ() + 0.5 - getZ());
            if (upNeeded < 0.3 || upNeeded > 1.3 || horiz > 1.3) {
                return false;
            }
            double nx = horiz < 1.0E-3 ? 0.0 : (orePos.getX() + 0.5 - getX()) / horiz;
            double nz = horiz < 1.0E-3 ? 0.0 : (orePos.getZ() + 0.5 - getZ()) / horiz;
            setDeltaMovement(nx * 0.2, 0.42, nz * 0.2);
            setJumping(true);
            return true;
        }

        /** 站上去后把位置坐正，避免半个身子挂在矿块外面 */
        private void snapToOreTop() {
            if (Math.abs(getX() - (orePos.getX() + 0.5)) > 0.3
                    || Math.abs(getZ() - (orePos.getZ() + 0.5)) > 0.3) {
                setPos(orePos.getX() + 0.5, orePos.getY() + 1.0, orePos.getZ() + 0.5);
            }
        }

        private void beginGnawing() {
            gnawOrePos = orePos.immutable();
            gnawTicks = GNAW_TICKS;
            setGnawingSync(true);
            setRetracted(true);
            resetMainAnimation();
        }

        @Override
        public void stop() {
            orePos = null;
        }
    }

    @Override
    protected boolean defaultTamed() {
        return false;
    }

    /** 不可繁殖 */
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return ModLoot.ORE_BUG_SLIME;
    }

    @Override
    protected RawAnimation idleAnimation() {
        return IDLE;
    }

    @Override
    protected RawAnimation moveAnimation() {
        return CRAWL;
    }

    @Override
    protected RawAnimation jumpAnimation() {
        return CRAWL;
    }

    @Override
    protected RawAnimation landAnimation() {
        return CRAWL;
    }

    /** 缩壳状态：受击时缩壳，动画停在最后一帧 */
    @Override
    protected RawAnimation sleepAnimation() {
        return RETRACT;
    }

    @Override
    protected boolean isCurledUp() {
        return isRetracted();
    }

    @Override
    protected boolean canMove() {
        return !isRetracted() && !isSleeping();
    }

    /** 出壳时先播 1.6 秒恢复动画 */
    @Override
    protected RawAnimation specialAnimation() {
        return recoveryAnimationTicks > 0 ? RECOVER : null;
    }
}
