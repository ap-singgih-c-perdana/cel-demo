package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineStringTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void stringEquality() {
        String json = """
        {
          "customer": { "tier": "PREFERRED" }
        }
        """;
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier == \"PREFERRED\"", payload));
    }

    @Test
    void stringInequality() {
        String json = """
        {
          "customer": { "tier": "PREFERRED" }
        }
        """;
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier != \"CLASSIC\"", payload));
    }

    @Test
    void startsWith() {
        String json = """
        {
          "order": { "merchantCode": "AHASS_LB01" }
        }
        """;
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.merchantCode.startsWith(\"AHASS\")", payload));
    }

    @Test
    void containsAndMatches() {
        String json = """
        {
          "additionalInfo": { "channel": "MOBILE_APP" },
          "order": { "id": "ORD-123" }
        }
        """;
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel.contains(\"APP\")", payload));
        assertTrue(ruleEngine.evalBoolean("order.id.matches('^ORD-.*')", payload));
    }
}
