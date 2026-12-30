package online.kingdomkeys.summonablearmor;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.HashMap;
import java.util.Map;

/**
 * Access to the curios saved in a summoner, keyed by slot identifier (Curios on NeoForge, Accessories on Fabric).
 * Has no dependency on those mods so the saved items are kept even if they are not installed.
 */
public class CuriosStorage {
    /** Limit imposed by {@link ItemContainerContents} */
    public static final int MAX_SLOTS_PER_TYPE = 256;

    public static Map<String, ItemContainerContents> getAll(ItemStack summoner) {
        return summoner.getOrDefault(ModComponents.CURIOS_INVENTORY.get(), Map.of());
    }

    public static boolean isEmpty(ItemStack summoner) {
        return getAll(summoner).isEmpty();
    }

    /**
     * @return a copy of the saved stack
     */
    public static ItemStack get(ItemStack summoner, String identifier, int index) {
        ItemContainerContents contents = getAll(summoner).get(identifier);
        return contents == null || index >= Utils.getSlots(contents) ? ItemStack.EMPTY : Utils.getStackInSlot(contents, index);
    }

    public static void set(ItemStack summoner, String identifier, int index, ItemStack stack) {
        Map<String, ItemContainerContents> all = new HashMap<>(getAll(summoner));
        ItemContainerContents contents = all.getOrDefault(identifier, ItemContainerContents.EMPTY);

        NonNullList<ItemStack> stacks = NonNullList.withSize(Math.max(Utils.getSlots(contents), index + 1), ItemStack.EMPTY);
        contents.copyInto(stacks);
        stacks.set(index, stack);

        if (stacks.stream().allMatch(ItemStack::isEmpty)) {
            all.remove(identifier);
        } else {
            all.put(identifier, ItemContainerContents.fromItems(stacks));
        }

        if (all.isEmpty()) {
            summoner.remove(ModComponents.CURIOS_INVENTORY.get());
        } else {
            summoner.set(ModComponents.CURIOS_INVENTORY.get(), Map.copyOf(all));
        }
    }
}
