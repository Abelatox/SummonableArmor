package online.kingdomkeys.summonablearmor;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SummonableArmor.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> INVENTORY = COMPONENTS.registerComponentType("inventory", builder -> builder.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> ARMOR_ID = COMPONENTS.registerComponentType("armor_id", builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).cacheEncoding());

    /** Curios saved in the summoner by slot identifier, use {@link CuriosStorage} to access it */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<String, ItemContainerContents>>> CURIOS_INVENTORY = COMPONENTS.registerComponentType("curios_inventory", builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, ItemContainerContents.CODEC)).networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ItemContainerContents.STREAM_CODEC)).cacheEncoding());
    /** ID of the summoner that equipped the curio */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> SUMMONED_CURIO = COMPONENTS.registerComponentType("summoned_curio", builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).cacheEncoding());
}
