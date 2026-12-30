package online.kingdomkeys.summonablearmor;

import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import online.kingdomkeys.summonablearmor.client.CuriosInventory;
import online.kingdomkeys.summonablearmor.client.SummonerMenu;

public class CurioStorageSlot extends SlotItemHandler {
    private final SummonerMenu menu;
    private final String identifier;
    private final int page;

    public CurioStorageSlot(SummonerMenu menu, CuriosInventory inventory, int index, int page, int xPosition, int yPosition) {
        super(inventory, index, xPosition, yPosition);
        this.menu = menu;
        this.identifier = inventory.getEntry(index).identifier();
        this.page = page;
    }

    public Component getSlotName() {
        return Utils.getCurioSlotName(identifier);
    }

    //Only the slots of the current page are displayed
    @Override
    public boolean isActive() {
        return menu.curiosPage == page;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    @Override
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        ResourceLocation icon = Utils.getCurioSlotIcon(identifier);
        return icon == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, icon);
    }
}
