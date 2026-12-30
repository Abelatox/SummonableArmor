package online.kingdomkeys.summonablearmor.integration;

import net.minecraft.world.item.ItemStack;

/**
 * A Curios (NeoForge) or Accessories (Fabric) slot of a player
 */
public interface WornSlot {
    String identifier();
    int index();

    ItemStack getStack();
    void setStack(ItemStack stack);

    boolean canEquip(ItemStack stack);
    boolean canUnequip();
}
