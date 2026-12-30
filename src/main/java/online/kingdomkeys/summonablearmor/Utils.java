package online.kingdomkeys.summonablearmor;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import online.kingdomkeys.summonablearmor.client.SummonerInventory;
import online.kingdomkeys.summonablearmor.integration.CuriosCompat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class Utils {

    public static ItemStack findBestSummonItem(Player player) {
        //If curios is loaded
        ItemStack best = null;
        if (isCuriosLoaded()) {
            try {
                best = CuriosCompat.findInCurios(player);
            } catch (Throwable ignored) {}
        }

        if(best != null) //If curios had one return it
            return best;

        // If not in Curios fallback to inventory
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof SummonerItem) {
                return stack;
            }
        }

        return null;
    }

    public static boolean isCuriosLoaded() {
        return ModList.get().isLoaded("curios");
    }

    /**
     * @return amount of slots to display for each Curios slot type: the ones the player has plus any other with saved items
     */
    public static Map<String, Integer> getCuriosLayout(Player player, ItemStack summoner) {
        Map<String, Integer> layout = new LinkedHashMap<>();
        if (isCuriosLoaded()) {
            CuriosCompat.addPlayerSlots(player, layout);
        }
        CuriosStorage.getAll(summoner).forEach((identifier, contents) -> layout.merge(identifier, contents.getSlots(), Math::max));
        return layout;
    }

    public static boolean canSaveCurio(Player player, String identifier, int index, ItemStack stack) {
        return isCuriosLoaded() && !stack.isEmpty() && !(stack.getItem() instanceof SummonerItem) && CuriosCompat.isValid(player, identifier, index, stack);
    }

    public static Component getCurioSlotName(String identifier) {
        return Component.translatable("curios.identifier." + identifier);
    }

    public static ResourceLocation getCurioSlotIcon(String identifier) {
        return isCuriosLoaded() ? CuriosCompat.getSlotIcon(identifier) : null;
    }

    /**
     * Moves the curios summoned by the given summoner back to it
     */
    public static void desummonCurios(Player player, ItemStack summoner) {
        UUID id = getArmorID(summoner);
        if (id != null && isCuriosLoaded() && !player.level().isClientSide) {
            CuriosCompat.desummon(player, summoner, id);
        }
    }

    /**
     * Once a summoned curio is taken out of its slot it's no longer linked to the summoner
     */
    public static void unlinkCurioInInventory(ItemStack stack, Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i) == stack) {
                stack.remove(ModComponents.SUMMONED_CURIO);
                return;
            }
        }
    }

    public static int getFreeSlotsForPlayer(Player player) {
        int free = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (ItemStack.matches(ItemStack.EMPTY, stack)) {
                free++;
            }
        }
        return free;
    }

    public static void swapStack(Inventory inv, int stack1, int stack2) {
        ItemStack tempStack = inv.getItem(stack2);
        inv.setItem(stack2, inv.getItem(stack1));
        inv.setItem(stack1, tempStack);
    }

    public static void armourTick(ItemStack stack, Entity entity, Level level, int slot) {
        if (entity instanceof Player player && !level.isClientSide) {
            ItemStack armorItem = Utils.findBestSummonItem(player);
            if(armorItem == null)
                return;
            UUID armorUUID = armorItem.getItem() != null ? Utils.getArmorID(armorItem) : null;

            if (Utils.hasArmorID(stack)) {
                if (Utils.getArmorID(stack).equals(armorUUID)) { //If UUID is the same check slots
                    //If the armor item is ticking outside an armor slot
                    if (!(player.getInventory().getItem(36) == stack || player.getInventory().getItem(37) == stack || player.getInventory().getItem(38) == stack || player.getInventory().getItem(39) == stack)) {
                        Utils.desummonArmour(player, stack, slot, true, true);
                    }
                } else {//If UUID is different remove
                    Utils.desummonArmour(player, stack, slot, false, true);
                }
            }
        }
    }

    public static void clearArmor(Player player, ItemStack stack) {
        if(hasArmorID(stack)) {
            UUID id = getArmorID(stack);
            for (int i = 36; i < 40; i++) {
                ItemStack armorStack = player.getInventory().getItem(i);
                if (hasArmorID(armorStack)) {
                    if (getArmorID(armorStack).equals(id)) {
                        player.getInventory().setItem(i, ItemStack.EMPTY);
                    }
                }
            }
        }
    }

    public static void desummonArmour(Player player, ItemStack stack, int slot, boolean sameUUID, boolean playSound) {
        if (sameUUID) {
            SummonerInventory summonerInventory = (SummonerInventory) Utils.findBestSummonItem(player).getCapability(Capabilities.ItemHandler.ITEM);
            if (stack.getItem() instanceof ArmorItem armorItem) {
                stack.remove(ModComponents.ARMOR_ID);
                summonerInventory.setStackInSlot(armorItem.getType().ordinal(), stack);
            }
        }
        player.getInventory().setItem(slot, ItemStack.EMPTY);
        if (playSound) {
            player.level().playSound(null, player.position().x(),player.position().y(),player.position().z(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.MASTER, 1f, 1.0f);
        }
    }

    public static boolean hasArmorID(ItemStack stack) {
        if (stack.getItem() instanceof SummonerItem || stack.getItem() instanceof ArmorItem) {
            return stack.has(ModComponents.ARMOR_ID);
        }
        return false;
    }

    public static UUID getArmorID(ItemStack stack) {
        if (hasArmorID(stack)) {
            return stack.get(ModComponents.ARMOR_ID);
        }
        return null;
    }

}