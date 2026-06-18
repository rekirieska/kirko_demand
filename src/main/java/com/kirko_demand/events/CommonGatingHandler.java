package com.kirko_demand.events;

import com.tyzsskills.api.TyzsSkillsAPI;
import com.kirko_demand.KirkoDemandMod;
import com.kirko_demand.config.KirkoDemandConfig;
import com.kirko_demand.util.KirkoDemandHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = KirkoDemandMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class CommonGatingHandler {

    private static final Map<Player, Long> lastMessageTime = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            if (!checkAndEnforceGating(player, stack, slot)) {
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        checkAndEnforceGating(player, event.getTo(), event.getSlot());
    }

    private static boolean checkAndEnforceGating(ServerPlayer player, ItemStack stack, EquipmentSlot slot) {
        Map<String, Integer> requirements = KirkoDemandHelper.getRequiredSkills(stack);
        if (requirements.isEmpty()) return true;

        for (Map.Entry<String, Integer> entry : requirements.entrySet()) {
            String skillId = entry.getKey();
            int required = entry.getValue();
            int current = TyzsSkillsAPI.skills().getSkillLevel(player, skillId);

            if (current < required) {
                ItemStack rejectedStack = stack.copy();
                player.setItemSlot(slot, ItemStack.EMPTY);
                player.drop(rejectedStack, false);
                player.inventoryMenu.broadcastChanges();
                player.inventoryMenu.broadcastChanges();

                sendRejectionMessage(player, required, skillId);
                return false;
            }
        }
        return true;
    }

    public static void sendRejectionMessage(ServerPlayer player, int required, String skillId) {
        long now = System.currentTimeMillis();
        long last = lastMessageTime.getOrDefault(player, 0L);
        long cooldown = KirkoDemandConfig.MESSAGE_COOLDOWN_TICKS.get() * 50L;

        if (now - last > cooldown) {
            Component skillName = Component.translatable("skill.tyzs_skills." + skillId + ".displayName");
            player.displayClientMessage(
                    Component.translatable("kirko_demand.message.rejected", required, skillName)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            lastMessageTime.put(player, now);
        }
    }
}