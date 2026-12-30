package online.kingdomkeys.summonablearmor.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import online.kingdomkeys.summonablearmor.EntityEvents;
import online.kingdomkeys.summonablearmor.Utils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    //Fabric's AFTER_DEATH event is too late, everything has already been dropped, including the summoner
    @SuppressWarnings("UnreachableCode")
    @Inject(at = @At("HEAD"), method = "die")
    private void beforeDeath(DamageSource source, CallbackInfo info) {
        ServerPlayer player = (ServerPlayer)((Object)this);
        EntityEvents.beforePlayerDrops(player);

        if (!player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            if (Utils.findBestSummonItem(player) != null) {
                EntityEvents.onLivingDeathEvent(player);
            }
            //The summoned armor is a copy so it must not drop
            for (int i = 36; i < 40; i++) {
                if (Utils.hasArmorID(player.getInventory().getItem(i))) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
            }
        }
    }
}
