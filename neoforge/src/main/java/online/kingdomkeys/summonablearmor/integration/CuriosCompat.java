package online.kingdomkeys.summonablearmor.integration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import online.kingdomkeys.summonablearmor.CuriosStorage;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.SummonerItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Only call this class if Curios is loaded
 */
public class CuriosCompat {
    private static final String SUMMONER_SLOT = SummonableArmor.MODID;

    private record CurioSlot(String identifier, int index, IDynamicStackHandler stacks) implements WornSlot {
        @Override
        public ItemStack getStack() {
            return stacks.getStackInSlot(index);
        }

        @Override
        public void setStack(ItemStack stack) {
            stacks.setStackInSlot(index, stack);
        }

        @Override
        public boolean canEquip(ItemStack stack) {
            return stacks.isItemValid(index, stack);
        }

        @Override
        public boolean canUnequip() {
            int count = getStack().getCount();
            return stacks.extractItem(index, count, true).getCount() == count;
        }
    }

    public static ItemStack findInCurios(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.getStacksHandler(SUMMONER_SLOT))
                .map(handler -> {
                    IDynamicStackHandler stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack stack = stacks.getStackInSlot(i);
                        if (stack.getItem() instanceof SummonerItem) {
                            return stack;
                        }
                    }
                    return null;
                }).orElse(null);
    }

    public static List<WornSlot> getWornSlots(Player player) {
        List<WornSlot> slots = new ArrayList<>();
        Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player);
        if (inventory.isEmpty()) {
            return slots;
        }
        for (Map.Entry<String, ICurioStacksHandler> entry : inventory.get().getCurios().entrySet()) {
            if (entry.getKey().equals(SUMMONER_SLOT) || !entry.getValue().isVisible()) {
                continue;
            }
            IDynamicStackHandler stacks = entry.getValue().getStacks();
            for (int i = 0; i < Math.min(stacks.getSlots(), CuriosStorage.MAX_SLOTS_PER_TYPE); i++) {
                slots.add(new CurioSlot(entry.getKey(), i, stacks));
            }
        }
        return slots;
    }

    public static boolean isValid(Player player, String identifier, int index, ItemStack stack) {
        return CuriosApi.isStackValid(new SlotContext(identifier, player, index, false, true), stack);
    }

    public static ResourceLocation getSlotIcon(String identifier) {
        return CuriosApi.getSlot(identifier, true).map(ISlotType::getIcon).orElse(null);
    }
}
