package online.kingdomkeys.summonablearmor.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import online.kingdomkeys.summonablearmor.CuriosStorage;
import online.kingdomkeys.summonablearmor.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exposes the curios saved in a summoner as a flat inventory.
 * Always reads from the item, so it can't go out of sync if the summoner changes while the menu is open.
 */
public class CuriosInventory implements IItemHandlerModifiable {
    public record Entry(String identifier, int index) {}

    private final Player player;
    private final ItemStack summoner;
    private final List<Entry> entries = new ArrayList<>();

    /**
     * @param layout amount of slots of each Curios slot type
     */
    public CuriosInventory(Player player, ItemStack summoner, Map<String, Integer> layout) {
        this.player = player;
        this.summoner = summoner;
        layout.forEach((identifier, size) -> {
            for (int i = 0; i < size; i++) {
                entries.add(new Entry(identifier, i));
            }
        });
    }

    public Entry getEntry(int slot) {
        return entries.get(slot);
    }

    @Override
    public int getSlots() {
        return entries.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        Entry entry = entries.get(slot);
        return CuriosStorage.get(summoner, entry.identifier(), entry.index());
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        Entry entry = entries.get(slot);
        CuriosStorage.set(summoner, entry.identifier(), entry.index(), stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !getStackInSlot(slot).isEmpty() || !isItemValid(slot, stack)) {
            return stack;
        }
        if (!simulate) {
            setStackInSlot(slot, stack.copyWithCount(1));
        }
        return stack.copyWithCount(stack.getCount() - 1);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stack = getStackInSlot(slot);
        ItemStack extracted = stack.split(amount);
        if (!simulate && !extracted.isEmpty()) {
            setStackInSlot(slot, stack);
        }
        return extracted;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        Entry entry = entries.get(slot);
        return Utils.canSaveCurio(player, entry.identifier(), entry.index(), stack);
    }
}
