package com.kirko_demand.config;

import java.util.Arrays;
import java.util.List;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class KirkoDemandConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue CUSTOM_SKILLS_MAX_LEVEL;
    public static final ModConfigSpec.DoubleValue WEAPON_REQUIREMENT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ARMOR_REQUIREMENT_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MANUAL_REQUIREMENTS;
    public static final ModConfigSpec.IntValue MESSAGE_COOLDOWN_TICKS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");
        CUSTOM_SKILLS_MAX_LEVEL = builder.comment("Maximum level for auto-generated skills (weapon_mastery, armor_mastery, magic_flow_control). Requires game restart if changed.")
                .defineInRange("custom_skills_max_level", 100, 1, 1000);
        MESSAGE_COOLDOWN_TICKS = builder.comment("Cooldown in ticks between warning messages")
                .defineInRange("message_cooldown_ticks", 40, 1, 1200);
        builder.pop();

        builder.push("auto_calculations");
        WEAPON_REQUIREMENT_MULTIPLIER = builder.comment("Multiplier applied to the weapon's attack damage")
                .defineInRange("weapon_requirement_multiplier", 1.0, 0.0, 100.0);
        ARMOR_REQUIREMENT_MULTIPLIER = builder.comment("Multiplier applied to the armor value")
                .defineInRange("armor_requirement_multiplier", 1.0, 0.0, 100.0);
        builder.pop();

        builder.push("manual_overrides");
        MANUAL_REQUIREMENTS = builder.comment("Format: modid:item_id=skill_id|level,skill_id2|level2")
                .defineListAllowEmpty("manual_requirements", Arrays.asList(
                        "minecraft:netherite_axe=weapon_mastery|15",
                        "minecraft:enchanted_golden_apple=magic_flow_control|10"
                ), o -> o instanceof String && ((String) o).contains("="));
        builder.pop();

        SPEC = builder.build();
    }

    public static void onConfigLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            com.kirko_demand.util.SkillGenerator.validateAndGenerateSkills(CUSTOM_SKILLS_MAX_LEVEL.get());
            com.kirko_demand.util.KirkoDemandHelper.buildCache();
        }
    }
}