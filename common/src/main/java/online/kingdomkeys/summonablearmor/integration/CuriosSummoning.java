package online.kingdomkeys.summonablearmor.integration;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import online.kingdomkeys.summonablearmor.CuriosStorage;
import online.kingdomkeys.summonablearmor.ModComponents;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.Utils;

import java.util.List;
import java.util.UUID;

/**
 * Unlike the armor, of which a copy is equipped, curios are moved between the summoner and the player.
 * They can hold their own data (backpacks, etc.) so there must never be two copies of them.
 */
public class CuriosSummoning {

    /**
     * @return the slots of the player except the one for the summoner itself, empty if there is no curios mod
     */
    public static List<WornSlot> getWornSlots(Player player) {
        return SummonableArmor.COMMON.isCuriosLoaded() ? SummonableArmor.COMMON.getWornSlots(player) : List.of();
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
                if (!slot.canUnequip()) {
                    continue;
                }
                int freeSlot = player.getInventory().getFreeSlot();
                if (freeSlot == -1) {
                    hadRoom = false;
                    continue;
                }
                slot.setStack(ItemStack.EMPTY);
                if (!slot.canEquip(saved)) {
                    slot.setStack(current);
                    continue;
                }
                current.remove(ModComponents.SUMMONED_CURIO.get());
                player.getInventory().setItem(freeSlot, current);
            } else if (!slot.canEquip(saved)) {
                continue;
            }

            CuriosStorage.set(summoner, slot.identifier(), slot.index(), ItemStack.EMPTY);
            saved.set(ModComponents.SUMMONED_CURIO.get(), summonerID);
            slot.setStack(saved);
        }
        return hadRoom;
    }

    /**
     * Moves the curios summoned by the given summoner back to it
     */
    public static void desummon(Player player, ItemStack summoner) {
        UUID id = Utils.getArmorID(summoner);
        if (id == null || player.level().isClientSide) {
            return;
        }
        for (WornSlot slot : getWornSlots(player)) {
            if (isSummonedBy(slot.getStack(), id)) {
                save(player, summoner, slot);
            }
        }
    }

    /**
     * Saves all the curios the player is wearing
     */
    public static void saveAll(Player player, ItemStack summoner) {
        for (WornSlot slot : getWornSlots(player)) {
            if (Utils.canSaveCurio(player, slot.identifier(), slot.index(), slot.getStack()) && slot.canUnequip()) {
                save(player, summoner, slot);
            }
        }
    }

    /**
     * Once a summoned curio is taken out of its slot it's no longer linked to the summoner
     */
    public static void unlinkIfInInventory(ItemStack stack, Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i) == stack) {
                stack.remove(ModComponents.SUMMONED_CURIO.get());
                return;
            }
        }
    }

    private static void save(Player player, ItemStack summoner, WornSlot slot) {
        ItemStack stack = slot.getStack();
        slot.setStack(ItemStack.EMPTY);
        stack.remove(ModComponents.SUMMONED_CURIO.get());
        if (CuriosStorage.get(summoner, slot.identifier(), slot.index()).isEmpty()) {
            CuriosStorage.set(summoner, slot.identifier(), slot.index(), stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    private static boolean isSummonedBy(ItemStack stack, UUID summonerID) {
        return !stack.isEmpty() && summonerID.equals(stack.get(ModComponents.SUMMONED_CURIO.get()));
    }
}
