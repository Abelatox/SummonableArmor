package online.kingdomkeys.summonablearmor.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import online.kingdomkeys.summonablearmor.menu.CurioStorageSlot;
import online.kingdomkeys.summonablearmor.SummonableArmor;
import online.kingdomkeys.summonablearmor.menu.SummonerMenu;

import java.util.Set;

public class SummonerScreen extends AbstractContainerScreen<SummonerMenu> {

    SummonerMenu menu;

    private float xMouse;
    private float yMouse;

    public SummonerScreen(SummonerMenu menu, Inventory pPlayerInventory, Component title) {
        super(menu, pPlayerInventory, title);
        minecraft = Minecraft.getInstance();
        this.menu = menu;
    }

    @Override
    protected void init() {
        this.imageHeight = 166;
        this.imageWidth = 176;

        super.init();

        if (menu.getCuriosPages() > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), b -> changeCuriosPage(-1)).bounds(leftPos + imageWidth + 2, topPos + 26, 16, 16).build());
            addRenderableWidget(Button.builder(Component.literal(">"), b -> changeCuriosPage(1)).bounds(leftPos + imageWidth + 2, topPos + 44, 16, 16).build());
        }
    }

    private void changeCuriosPage(int change) {
        menu.curiosPage = Math.floorMod(menu.curiosPage + change, menu.getCuriosPages());
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {
        super.renderTooltip(guiGraphics, x, y);
        if (hoveredSlot instanceof CurioStorageSlot curioSlot && !curioSlot.hasItem() && menu.getCarried().isEmpty()) {
            guiGraphics.renderTooltip(font, curioSlot.getSlotName(), x, y);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
        pGuiGraphics.drawString(this.font, this.title, 77, this.titleLabelY, 4210752, false);
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        ItemStack stack = menu.pauldron;
        if (!minecraft.player.getInventory().hasAnyOf(Set.of(stack.getItem()))) {
            onClose();
        }

        this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        renderTooltip(pGuiGraphics, pMouseX, pMouseY);
        this.xMouse = (float)pMouseX;
        this.yMouse = (float)pMouseY;
    }

    @Override
    public void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int xPos = (width - imageWidth) / 2;
        int yPos = (height / 2) - (imageHeight / 2);
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(SummonableArmor.MODID, "textures/gui/summoner_inv.png");
        guiGraphics.blit(texture, xPos, yPos, 0, 0, imageWidth, imageHeight);
        for (Slot slot : menu.slots) {
            if (slot instanceof CurioStorageSlot && slot.isActive()) {
                //Reuse the background of the first inventory slot
                guiGraphics.blit(texture, leftPos + slot.x - 1, topPos + slot.y - 1, 7, 83, 18, 18);
            }
        }
        LocalPlayer clone = new LocalPlayer(minecraft, minecraft.level, minecraft.getConnection(), minecraft.player.getStats(), minecraft.player.getRecipeBook(), false, false);
        clone.getInventory().armor.set(3, menu.pauldronInv.getStackInSlot(0));
        clone.getInventory().armor.set(2, menu.pauldronInv.getStackInSlot(1));
        clone.getInventory().armor.set(1, menu.pauldronInv.getStackInSlot(2));
        clone.getInventory().armor.set(0, menu.pauldronInv.getStackInSlot(3));
        InventoryScreen.renderEntityInInventoryFollowsMouse(guiGraphics, this.leftPos + 26, this.topPos + 8, this.leftPos + 75, this.topPos + 78, 30, 0.0625F,this.xMouse, this.yMouse, clone);
    }
}