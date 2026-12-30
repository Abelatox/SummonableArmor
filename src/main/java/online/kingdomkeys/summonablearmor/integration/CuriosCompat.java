package online.kingdomkeys.summonablearmor.integration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import online.kingdomkeys.summonablearmor.CuriosStorage;
import online.kingdomkeys.summonablearmor.ModComponents;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.SummonerItem;
import online.kingdomkeys.summonablearmor.Utils;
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
import java.util.UUID;

/**
 * Only call this class if Curios is loaded.
 * <p>
 * Unlike the armor, of which a copy is equipped, curios are moved between the summoner and the player.
 * They can hold their own data (backpacks, etc.) so there must never be two copies of them.
 */
public class CuriosCompat {
    private static final String SUMMONER_SLOT = SummonableArmor.MODID;

    /** Slot being worn by the player */
    private record WornSlot(String identifier, int index, IDynamicStackHandler stacks) {
        ItemStack getStack() {
            return stacks.getStackInSlot(index);
        }

        void setStack(ItemStack stack) {
            stacks.setStackInSlot(index, stack);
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

    /**
     * Adds the amount of slots of each type the player has, except the one for the summoner itself
     */
    public static void addPlayerSlots(Player player, Map<String, Integer> layout) {
        for (WornSlot slot : getWornSlots(player)) {
            layout.merge(slot.identifier(), slot.index() + 1, Math::max);
        }
    }

    public static boolean isValid(Player player, String identifier, int index, ItemStack stack) {
        return CuriosApi.isStackValid(new SlotContext(identifier, player, index, false, true), stack);
    }

    public static ResourceLocation getSlotIcon(String identifier) {
        return CuriosApi.getSlot(identifier, true).map(ISlotType::getIcon).orElse(null);
    }

    public static boolean hasSummonedCurios(Player player, UUID summonerID) {
        return getWornSlots(player).stream().anyMatch(slot -> isSummonedBy(slot.getStack(), summonerID));
    }

    /**
     * Equips the curios saved in the summoner, moving the ones in their slots to the inventory
     * @return false if some couldn't be equipped because there is no space in the inventory
     */
    public static boolean summon(Player player, ItemStack summoner, UUID summonerID) {
        boolean hadRoom = true;
        for (WornSlot slot : getWornSlots(player)) {
            ItemStack saved = CuriosStorage.get(summoner, slot.identifier(), slot.index());
            if (saved.isEmpty()) {
                continue;
            }

            ItemStack current = slot.getStack();
            if (!current.isEmpty()) {
                //Respect the curios that can't be unequipped, like the ones with curse of binding
                if (slot.stacks().extractItem(slot.index(), current.getCount(), true).getCount() != current.getCount()) {
                    continue;
                }
                int freeSlot = player.getInventory().getFreeSlot();
                if (freeSlot == -1) {
                    hadRoom = false;
                    continue;
                }
                slot.setStack(ItemStack.EMPTY);
                if (!slot.stacks().isItemValid(slot.index(), saved)) {
                    slot.setStack(current);
                    continue;
                }
                player.getInventory().setItem(freeSlot, current);
                current.remove(ModComponents.SUMMONED_CURIO);
            } else if (!slot.stacks().isItemValid(slot.index(), saved)) {
                continue;
            }

            CuriosStorage.set(summoner, slot.identifier(), slot.index(), ItemStack.EMPTY);
            saved.set(ModComponents.SUMMONED_CURIO, summonerID);
            slot.setStack(saved);
        }
        return hadRoom;
    }

    /**
     * Moves the curios summoned by the summoner back to it
     */
    public static void desummon(Player player, ItemStack summoner, UUID summonerID) {
        for (WornSlot slot : getWornSlots(player)) {
            if (isSummonedBy(slot.getStack(), summonerID)) {
                save(player, summoner, slot);
            }
        }
    }

    /**
     * Saves all the curios the player is wearing
     */
    public static void saveAll(Player player, ItemStack summoner) {
        for (WornSlot slot : getWornSlots(player)) {
            ItemStack stack = slot.getStack();
            if (Utils.canSaveCurio(player, slot.identifier(), slot.index(), stack)
                    && slot.stacks().extractItem(slot.index(), stack.getCount(), true).getCount() == stack.getCount()) {
                save(player, summoner, slot);
            }
        }
    }

    private static void save(Player player, ItemStack summoner, WornSlot slot) {
        ItemStack stack = slot.getStack();
        slot.setStack(ItemStack.EMPTY);
        stack.remove(ModComponents.SUMMONED_CURIO);
        if (CuriosStorage.get(summoner, slot.identifier(), slot.index()).isEmpty()) {
            CuriosStorage.set(summoner, slot.identifier(), slot.index(), stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    private static boolean isSummonedBy(ItemStack stack, UUID summonerID) {
        return !stack.isEmpty() && summonerID.equals(stack.get(ModComponents.SUMMONED_CURIO));
    }

    private static List<WornSlot> getWornSlots(Player player) {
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
                slots.add(new WornSlot(entry.getKey(), i, stacks));
            }
        }
        return slots;
    }
}
