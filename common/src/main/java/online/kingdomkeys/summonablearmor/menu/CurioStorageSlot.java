package online.kingdomkeys.summonablearmor.menu;

import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.Utils;

public class CurioStorageSlot extends PauldronSlot {
    private final SummonerMenu menu;
    private final String identifier;
    private final int page;
    private final Level level;

    public CurioStorageSlot(SummonerMenu menu, CuriosInventory inventory, int slot, int page, int x, int y) {
        super(inventory, slot, x, y);
        this.menu = menu;
        this.identifier = inventory.getEntry(slot).identifier();
        this.page = page;
        this.level = inventory.getLevel();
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
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        ResourceLocation icon = SummonableArmor.COMMON.isCuriosLoaded() ? SummonableArmor.COMMON.getCurioSlotIcon(level, identifier) : null;
        return icon == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, icon);
    }
}
