package cn.blockforge.generated.neoforgeworneoforgewo.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;

/**
 * 契约石板里存的那份"契约"数据（数据组件）。
 *
 * - uuid/name：绑定的生物；
 * - dimension/x/y/z：上次记录的位置（生物卸载时也能显示最后坐标）；
 * - stored：true 表示生物已被收进石板（保存了完整 NBT），false 表示还在外面；
 * - savedEntity：收回时保存的生物完整 NBT（放出时用它原样重建）；
 * - hp/maxHp/effects：悬浮提示要显示的状态快照，生物在已加载区域时每 10 tick 刷新一次。
 *   effects 每条形如 "效果描述ID;等级;剩余tick"，提示里现场翻译。
 */
public record ContractData(
        UUID uuid,
        String name,
        String dimension,
        double x,
        double y,
        double z,
        boolean stored,
        Optional<CompoundTag> savedEntity,
        float hp,
        float maxHp,
        List<String> effects) {

    public static final Codec<ContractData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("uuid").forGetter(ContractData::uuid),
            Codec.STRING.fieldOf("name").forGetter(ContractData::name),
            Codec.STRING.fieldOf("dimension").forGetter(ContractData::dimension),
            Codec.DOUBLE.fieldOf("x").forGetter(ContractData::x),
            Codec.DOUBLE.fieldOf("y").forGetter(ContractData::y),
            Codec.DOUBLE.fieldOf("z").forGetter(ContractData::z),
            Codec.BOOL.fieldOf("stored").forGetter(ContractData::stored),
            CompoundTag.CODEC.optionalFieldOf("saved_entity").forGetter(ContractData::savedEntity),
            Codec.FLOAT.fieldOf("hp").forGetter(ContractData::hp),
            Codec.FLOAT.fieldOf("maxHp").forGetter(ContractData::maxHp),
            Codec.STRING.listOf().fieldOf("effects").forGetter(ContractData::effects))
            .apply(instance, ContractData::new));
}
