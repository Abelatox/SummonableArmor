package online.kingdomkeys.summonablearmor.integration;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.data.SlotTypeLoader;
import io.wispforest.accessories.menu.ArmorSlotTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import online.kingdomkeys.summonablearmor.CuriosStorage;
import online.kingdomkeys.summonablearmor.ModItems;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.SummonerItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Only call this class if Accessories is loaded
 */
public class AccessoriesCompat {
    private static final String SUMMONER_SLOT = SummonableArmor.MODID;

    private record AccessorySlot(String identifier, int index, AccessoriesContainer container) implements WornSlot {
        @Override
        public ItemStack getStack() {
            return container.getAccessories().getItem(index);
        }

        @Override
        public void setStack(ItemStack stack) {
            container.getAccessories().setItem(index, stack);
        }

        @Override
        public boolean canEquip(ItemStack stack) {
            //The container would delete what exceeds the limit
            return stack.getCount() <= container.getAccessories().getMaxStackSize(stack)
                    && container.slotType() != null
                    && AccessoriesAPI.canInsertIntoSlot(stack, container.createReference(index));
        }

        @Override
        public boolean canUnequip() {
            return AccessoriesAPI.canUnequip(getStack(), container.createReference(index));
        }
    }

    public static void init() {
        //By default accessories are equipped on right click, but that has to open the summoner's menu
        AccessoriesAPI.registerAccessory(ModItems.armorSummoner.get(), new Accessory() {
            @Override
            public boolean canEquipFromUse(ItemStack stack) {
                return false;
            }
        });
    }

    public static ItemStack findInAccessories(Player player) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability != null) {
            for (SlotEntryReference slot : capability.getAllEquipped()) {
                if (slot.stack().getItem() instanceof SummonerItem) {
                    return slot.stack();
                }
            }
        }
        return null;
    }

    public static List<WornSlot> getWornSlots(Player player) {
        List<WornSlot> slots = new ArrayList<>();
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) {
            return slots;
        }
        for (Map.Entry<String, AccessoriesContainer> entry : capability.getContainers().entrySet()) {
            //Accessories also has slots for the armor, which is already handled by the summoner
            if (entry.getKey().equals(SUMMONER_SLOT) || ArmorSlotTypes.isArmorType(entry.getKey())) {
                continue;
            }
            for (int i = 0; i < Math.min(entry.getValue().getSize(), CuriosStorage.MAX_SLOTS_PER_TYPE); i++) {
                slots.add(new AccessorySlot(entry.getKey(), i, entry.getValue()));
            }
        }
        return slots;
    }

    public static boolean isValid(Player player, String identifier, int index, ItemStack stack) {
        SlotType type = SlotTypeLoader.getSlotType(player.level(), identifier);
        return type != null && AccessoriesAPI.getPredicateResults(type.validators(), player.level(), player, type, index, stack);
    }

    public static ResourceLocation getSlotIcon(Level level, String identifier) {
        SlotType type = SlotTypeLoader.getSlotType(level, identifier);
        return type == null ? null : type.icon();
    }

    public static Component getSlotName(String identifier) {
        return Component.translatable("accessories.slot." + identifier.replace(":", "."));
    }
}
