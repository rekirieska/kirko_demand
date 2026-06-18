package com.kirko_demand.events;

import com.tyzsskills.api.TyzsSkillsAPI;
import com.kirko_demand.KirkoDemandMod;
import com.kirko_demand.util.KirkoDemandHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Map;

@EventBusSubscriber(modid = KirkoDemandMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class TooltipEventHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();

        if (player == null) return;

        Map<String, Integer> requirements = KirkoDemandHelper.getRequiredSkills(stack);
        if (requirements.isEmpty()) return;

        event.getToolTip().add(Component.empty());
        event.getToolTip().add(Component.translatable("kirko_demand.tooltip.requirements").withStyle(ChatFormatting.GOLD));

        for (Map.Entry<String, Integer> entry : requirements.entrySet()) {
            String skillId = entry.getKey();
            int required = entry.getValue();
            int current = TyzsSkillsAPI.client().getSkillLevel(skillId);

            ChatFormatting color = current >= required ? ChatFormatting.GREEN : ChatFormatting.RED;
            Component skillName = Component.translatable("skill.tyzs_skills." + skillId + ".displayName");

            event.getToolTip().add(Component.literal(" - ")
                    .append(skillName)
                    .append(Component.literal(": " + required))
                    .withStyle(color));
        }
    }
}