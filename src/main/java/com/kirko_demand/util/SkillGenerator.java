package com.kirko_demand.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kirko_demand.KirkoDemandMod;
import net.neoforged.fml.loading.FMLPaths;

import java.io.BufferedWriter;
import java.io.Reader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class SkillGenerator {

    public static void validateAndGenerateSkills(int maxLevel) {
        Path skillsDir = FMLPaths.CONFIGDIR.get().resolve("tyzs_skills/custom/skills");
        try {
            Files.createDirectories(skillsDir);

            checkAndCreate(skillsDir, "weapon_mastery", "minecraft:textures/item/iron_sword.png", "minecraft:generic.attack_damage", 0.05, maxLevel);
            checkAndCreate(skillsDir, "armor_mastery", "minecraft:textures/item/iron_chestplate.png", "minecraft:generic.armor", 0.05, maxLevel);
            checkAndCreate(skillsDir, "magic_flow_control", "minecraft:textures/item/amethyst_shard.png", "minecraft:generic.luck", 0.01, maxLevel);

        } catch (IOException e) {
            KirkoDemandMod.LOGGER.error("Failed to validate/generate custom skills for Tyzs Skills", e);
        }
    }

    private static void checkAndCreate(Path dir, String id, String iconPath, String attribute, double step, int maxLevel) throws IOException {
        Path filePath = dir.resolve(id + ".json");
        boolean needsGeneration = true;

        if (Files.exists(filePath)) {
            try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("maximumLevel") && json.get("maximumLevel").getAsInt() == maxLevel) {
                    if (json.has("modifiers") && json.getAsJsonArray("modifiers").size() > 0) {
                        needsGeneration = false;
                    }
                }
            } catch (Exception e) {
                KirkoDemandMod.LOGGER.warn("Skill file {} is corrupted or invalid. Regenerating...", id);
            }
        }

        if (needsGeneration) {
            String jsonTemplate = """
            {
              "active": true,
              "id": "%s",
              "maximumLevel": %d,
              "prices": [%s],
              "type": "CUSTOM",
              "category": "abilities",
              "icon": "%s",
              "displayName": "skill.tyzs_skills.%s.displayName",
              "description": "skill.tyzs_skills.%s.description",
              "modifiers": [
                {
                  "attribute": "%s",
                  "operation": "ADD_VALUE",
                  "values": [%s],
                  "unit": ""
                }
              ],
              "customValues": {},
              "config": {}
            }
            """;

            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write(String.format(Locale.ROOT, jsonTemplate, id, maxLevel, generatePrices(maxLevel), iconPath, id, id, attribute, generateValues(maxLevel, step)));
                KirkoDemandMod.LOGGER.info("Successfully generated/updated custom skill: {}", id);
            }
        }
    }

    private static String generatePrices(int maxLevel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= maxLevel; i++) {
            sb.append(i);
            if (i < maxLevel) sb.append(", ");
        }
        return sb.toString();
    }

    private static String generateValues(int maxLevel, double step) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= maxLevel; i++) {
            sb.append(String.format(Locale.ROOT, "%.2f", i * step));
            if (i < maxLevel) sb.append(", ");
        }
        return sb.toString();
    }
}