package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineEventTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void simpleEvent() {
        String json = """
        {
          "event": { "eventCode": "ACCOUNT_LINKED" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("event.eventCode == \"ACCOUNT_LINKED\"", p));
    }

    @Test
    void eventWithCustomer() {
        String json = """
        {
          "event": { "eventCode": "ACCOUNT_LINKED" },
          "customer": { "tier": "PREFERRED" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("event.eventCode == \"ACCOUNT_LINKED\" && customer.tier == \"PREFERRED\"", p));
    }

    @Test
    void eventWithoutOrder() {
        String json = """
        {
          "event": { "eventCode": "PROFILE_UPDATED" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order == {}  && event.eventCode == \"PROFILE_UPDATED\"", p));
    }
}
