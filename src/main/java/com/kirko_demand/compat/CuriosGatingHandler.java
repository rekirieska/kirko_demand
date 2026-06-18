package com.kirko_demand.compat;

import com.tyzsskills.api.TyzsSkillsAPI;
import com.kirko_demand.events.CommonGatingHandler;
import com.kirko_demand.util.KirkoDemandHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;

import java.util.Map;

public class CuriosGatingHandler {

    @SubscribeEvent
    public static void onCurioCanEquip(CurioCanEquipEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack stack = event.getStack();
        Map<String, Integer> requirements = KirkoDemandHelper.getRequiredSkills(stack);

        for (Map.Entry<String, Integer> entry : requirements.entrySet()) {
            int current = TyzsSkillsAPI.skills().getSkillLevel(player, entry.getKey());
            if (current < entry.getValue()) {
                event.setEquipResult(TriState.FALSE);
                CommonGatingHandler.sendRejectionMessage(player, entry.getValue(), entry.getKey());
                break;
            }
        }
    }
}