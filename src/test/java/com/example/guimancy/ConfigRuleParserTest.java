package com.example.guimancy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConfigRuleParserTest {

    @Test
    void parsesItemAndTagCategoryRule() {
        var parsed = ConfigRuleParser.parseIdentifierRule("minecraft:diamond=ores_resources");
        assertTrue(parsed.isPresent());
        assertEquals("minecraft:diamond", parsed.get().identifier());
        assertEquals("ores_resources", parsed.get().categoryId());
    }

    @Test
    void parsesNamespaceRule() {
        var parsed = ConfigRuleParser.parseNamespaceRule("create=crafting_materials");
        assertTrue(parsed.isPresent());
        assertEquals("create", parsed.get().identifier());
        assertEquals("crafting_materials", parsed.get().categoryId());
    }

    @Test
    void rejectsMalformedRules() {
        assertTrue(ConfigRuleParser.parseIdentifierRule("=miscellaneous").isEmpty());
        assertTrue(ConfigRuleParser.parseIdentifierRule("minecraft:diamond=misc=other").isEmpty());
        assertTrue(ConfigRuleParser.parseNamespaceRule("minecraft:item=miscellaneous").isEmpty());
    }
}
