package online.kingdomkeys.summonablearmor.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import online.kingdomkeys.summonablearmor.CurioStorageSlot;
import online.kingdomkeys.summonablearmor.PauldronSlot;

import java.util.LinkedHashMap;
import java.util.Map;

public class SummonerMenu extends AbstractContainerMenu {

    public static final int CURIOS_COLUMNS = 5, CURIOS_ROWS = 3;
    public static final int CURIOS_PER_PAGE = CURIOS_COLUMNS * CURIOS_ROWS;

    public static SummonerMenu fromNetwork(int windowId, Inventory inv, FriendlyByteBuf buf) {
        InteractionHand hand = buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        Map<String, Integer> curiosLayout = buf.readMap(LinkedHashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readVarInt);
        return new SummonerMenu(windowId, inv, inv.player.getItemInHand(hand), curiosLayout);
    }

    public static void toNetwork(FriendlyByteBuf buf, InteractionHand hand, Map<String, Integer> curiosLayout) {
        buf.writeBoolean(hand == InteractionHand.MAIN_HAND);
        buf.writeMap(curiosLayout, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeVarInt);
    }

    public final ItemStack pauldron;
    public final IItemHandlerModifiable pauldronInv;
    public final CuriosInventory curiosInv;

    /** Page of curios being displayed, only relevant for the client */
    public int curiosPage = 0;

    /** Index of the first slot of the player inventory */
    private final int playerSlotsStart;

    public SummonerMenu(int windowId, Inventory playerInv, ItemStack pauldron, Map<String, Integer> curiosLayout) {
        super(ModMenus.PAULDRON.get(), windowId);
        this.pauldron = pauldron;
        int i, j;

        pauldronInv = (IItemHandlerModifiable) pauldron.getCapability(Capabilities.ItemHandler.ITEM);
        curiosInv = new CuriosInventory(playerInv.player, pauldron, curiosLayout);

        for (i = 0; i < pauldronInv.getSlots(); ++i) {
            addSlot(new PauldronSlot(pauldronInv, i, 8,8+i * 18));
        }

        for (i = 0; i < curiosInv.getSlots(); ++i) {
            int posInPage = i % CURIOS_PER_PAGE;
            int x = 80 + (posInPage % CURIOS_COLUMNS) * 18;
            int y = 26 + (posInPage / CURIOS_COLUMNS) * 18;
            addSlot(new CurioStorageSlot(this, curiosInv, i, i / CURIOS_PER_PAGE, x, y));
        }

        playerSlotsStart = this.slots.size();

        for (i = 0; i < 3; ++i) {
            for (j = 0; j < 9; ++j) {
                addSlot(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (i = 0; i < 9; ++i) {
            addSlot(new Slot(playerInv, i, 8 + i * 18, 142));
        }
    }

    public int getCuriosPages() {
        return (curiosInv.getSlots() + CURIOS_PER_PAGE - 1) / CURIOS_PER_PAGE;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < playerSlotsStart) {
                if (!this.moveItemStackTo(itemstack1, playerSlotsStart, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, playerSlotsStart, false)) {
                return ItemStack.EMPTY;
            }

            //The summoner's slots return copies, so what's left has to be set back
            slot.set(itemstack1.isEmpty() ? ItemStack.EMPTY : itemstack1);
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getInventory().contains(pauldron);
    }
}
