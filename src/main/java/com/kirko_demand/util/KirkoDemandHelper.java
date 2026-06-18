package com.kirko_demand.util;

import com.kirko_demand.config.KirkoDemandConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class KirkoDemandHelper {

    private static final Map<String, Map<String, Integer>> specificCache = new ConcurrentHashMap<>();

    public static void buildCache() {
        specificCache.clear();
        List<? extends String> lines = KirkoDemandConfig.MANUAL_REQUIREMENTS.get();
        for (String line : lines) {
            String[] parts = line.split("=");
            if (parts.length == 2) {
                String itemId = parts[0].trim();
                String[] skills = parts[1].split(",");
                Map<String, Integer> requirements = new ConcurrentHashMap<>();
                for (String skillEntry : skills) {
                    String[] skillParts = skillEntry.split("\\|");
                    if (skillParts.length == 2) {
                        try {
                            requirements.put(skillParts[0].trim(), Integer.parseInt(skillParts[1].trim()));
                        } catch (NumberFormatException ignored) {}
                    }
                }
                if (!requirements.isEmpty()) {
                    specificCache.put(itemId, requirements);
                }
            }
        }
    }

    private static double getAttributeValue(ItemStack stack, Holder<Attribute> attribute) {
        double totalValue = 0.0;
        // Проверка модификаторов во всех возможных слотах экипировки для данного предмета
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            final double[] slotValue = {0.0};
            stack.forEachModifier(slot, (attributeHolder, attributeModifier) -> {
                if (attributeHolder.is(attribute)) {
                    slotValue[0] += attributeModifier.amount();
                }
            });
            totalValue += slotValue[0];
        }
        return totalValue;
    }

    public static Map<String, Integer> getRequiredSkills(ItemStack stack) {
        if (stack.isEmpty()) return Collections.emptyMap();

        Item item = stack.getItem();

        if (item instanceof TieredItem tiered &&
                tiered.getTier() == Tiers.WOOD) {
            return Collections.emptyMap();
        }

        String registryName = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();

        if (specificCache.containsKey(registryName)) {
            return specificCache.get(registryName);
        }

        Map<String, Integer> requirements = new ConcurrentHashMap<>();

        double damage = getAttributeValue(stack, Attributes.ATTACK_DAMAGE);

        if (damage > 0) {
            double multiplier = KirkoDemandConfig.WEAPON_REQUIREMENT_MULTIPLIER.get();
            int level = (int)(damage * multiplier);
            if (level > 0) {
                requirements.put("weapon_mastery", Math.max(1, Math.min(100, level)));
            }
        }

        double armor = getAttributeValue(stack, Attributes.ARMOR);
        if (armor > 0) {
            double multiplier = KirkoDemandConfig.ARMOR_REQUIREMENT_MULTIPLIER.get();
            int level = (int)(armor * multiplier);
            if (level > 0) {
                requirements.put("armor_mastery", Math.max(1, Math.min(100, level)));
            }
        }

        return requirements;
    }
}