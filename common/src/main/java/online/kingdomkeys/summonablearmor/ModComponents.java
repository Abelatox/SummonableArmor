package online.kingdomkeys.summonablearmor;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class ModComponents {
    public static void init() {}

    public static final Supplier<DataComponentType<ItemContainerContents>> INVENTORY = SummonableArmor.COMMON.registerComponent("inventory", () -> new DataComponentType.Builder<ItemContainerContents>().persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding().build());
    public static final Supplier<DataComponentType<UUID>> ARMOR_ID = SummonableArmor.COMMON.registerComponent("armor_id", () -> new DataComponentType.Builder<UUID>().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).cacheEncoding().build());

    /** Curios saved in the summoner by slot identifier, use {@link CuriosStorage} to access it */
    public static final Supplier<DataComponentType<Map<String, ItemContainerContents>>> CURIOS_INVENTORY = SummonableArmor.COMMON.registerComponent("curios_inventory", () -> new DataComponentType.Builder<Map<String, ItemContainerContents>>().persistent(Codec.unboundedMap(Codec.STRING, ItemContainerContents.CODEC)).networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ItemContainerContents.STREAM_CODEC)).cacheEncoding().build());
    /** ID of the summoner that equipped the curio */
    public static final Supplier<DataComponentType<UUID>> SUMMONED_CURIO = SummonableArmor.COMMON.registerComponent("summoned_curio", () -> new DataComponentType.Builder<UUID>().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).cacheEncoding().build());
}
