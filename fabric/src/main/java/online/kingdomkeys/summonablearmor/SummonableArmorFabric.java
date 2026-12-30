package online.kingdomkeys.summonablearmor;

import net.fabricmc.api.ModInitializer;
import online.kingdomkeys.summonablearmor.integration.AccessoriesCompat;

public class SummonableArmorFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        SummonableArmor.init();
        if (SummonableArmor.COMMON.isCuriosLoaded()) {
            AccessoriesCompat.init();
        }
        FabricEvents.JOIN_WORLD.register((entity, level) -> EntityEvents.onItemDropped(entity));
        FabricEvents.ITEM_TOSS.register(EntityEvents::onItemToss);
        //Player deaths are handled in ServerPlayerMixin
    }
}
