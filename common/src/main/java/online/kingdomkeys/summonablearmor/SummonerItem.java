package online.kingdomkeys.summonablearmor;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import online.kingdomkeys.summonablearmor.integration.CuriosSummoning;
import online.kingdomkeys.summonablearmor.menu.SummonerMenu;
import online.kingdomkeys.summonablearmor.menu.IInventory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SummonerItem extends Item {
    String textureName;

    public SummonerItem(Properties properties, String textureName) {
        super(properties);
        this.textureName = textureName;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Utils.clearArmor(player, stack);
        if (player instanceof ServerPlayer serverPlayer) {
            CuriosSummoning.desummon(player, stack);
            Map<String, Integer> curiosLayout = Utils.getCuriosLayout(player, stack);
            MenuProvider container = new SimpleMenuProvider((w, p, pl) -> new SummonerMenu(w, p, stack, curiosLayout), stack.getHoverName());
            SummonableArmor.COMMON.openMenu(serverPlayer, container, buf -> SummonerMenu.toNetwork(buf, hand, curiosLayout));
        }
        return super.use(level, player, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (!stack.has(ModComponents.ARMOR_ID.get())) {
            stack.set(ModComponents.ARMOR_ID.get(), UUID.randomUUID());
        }
        super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return pStack.getRarity() == Rarity.EPIC;
    }

    public String getTextureName() {
        return textureName;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> tooltip, TooltipFlag flagIn) {
        IInventory pauldronInventory = SummonableArmor.COMMON.getInventory(stack);
        if(pauldronInventory == null)
            return;

        if (!pauldronInventory.getStackInSlot(0).isEmpty()) {
            tooltip.add(Component.literal(Component.translatable(SummonableArmor.MODID+".helmet").getString() + ": " + pauldronInventory.getStackInSlot(0).getHoverName().getString()));
        }
        if (!pauldronInventory.getStackInSlot(1).isEmpty()) {
            tooltip.add(Component.literal(Component.translatable(SummonableArmor.MODID+".chestplate").getString() + ": " + pauldronInventory.getStackInSlot(1).getHoverName().getString()));
        }
        if (!pauldronInventory.getStackInSlot(2).isEmpty()) {
            tooltip.add(Component.literal(Component.translatable(SummonableArmor.MODID+".leggings").getString() + ": " + pauldronInventory.getStackInSlot(2).getHoverName().getString()));
        }
        if (!pauldronInventory.getStackInSlot(3).isEmpty()) {
            tooltip.add(Component.literal(Component.translatable(SummonableArmor.MODID+".boots").getString() + ": " + pauldronInventory.getStackInSlot(3).getHoverName().getString()));
        }

        CuriosStorage.getAll(stack).forEach((identifier, contents) -> contents.nonEmptyItems().forEach(curio ->
            tooltip.add(Component.empty().append(Utils.getCurioSlotName(identifier)).append(": ").append(curio.getHoverName()))
        ));

        if (flagIn.isAdvanced()) {
            if (stack.has(ModComponents.ARMOR_ID.get())) {
                tooltip.add(Component.translatable(ChatFormatting.RED + "DEBUG:"));
                tooltip.add(Component.translatable(ChatFormatting.WHITE + stack.get(ModComponents.ARMOR_ID.get()).toString()));
            }
        }
    }

    /*

    @Override
    public boolean canGrindstoneRepair(ItemStack stack) {
        return isFoil(stack);
    }

     */

}
