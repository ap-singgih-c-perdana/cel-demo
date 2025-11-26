package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineServiceTest {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void testOrderAmount() {

        String json = """
        {
          "order": {
            "amount": 550000
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);

        boolean result = ruleEngine.evalBoolean(
                "order.amount > 300000",
                payload
        );

        assertTrue(result);
    }

    @Test
    void testOrderItemsExists() {

        String json = """
        {
          "order": {
            "items": [
              { "group": "OLI", "amount": 150000 },
              { "group": "SERVICE", "amount": 400000 }
            ]
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);
        boolean result = ruleEngine.evalBoolean(
                "order.items.exists(i, i.group == \"OLI\")", payload);
        assertTrue(result);
    }

    @Test
    void testEvent() {

        String json = """
        {
          "event": {
            "eventCode": "ACCOUNT_LINKED",
            "source": "MERCHANT_APP"
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);

        boolean result = ruleEngine.evalBoolean(
                "event.eventCode == \"ACCOUNT_LINKED\"",
                payload
        );

        assertTrue(result);
    }

    @Test
    void testCustomerTier() {

        String json = """
        {
          "customer": {
            "tier": "PREFERRED"
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);

        boolean result = ruleEngine.evalBoolean("customer.tier == \"PREFERRED\"",payload);
        assertTrue(result);
    }

    @Test
    void testAdditionalInfo() {
        String json = """
        {
          "additionalInfo": {
            "channel": "MOBILE_APP"
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);
        boolean result = ruleEngine.evalBoolean(
                "additionalInfo.channel == \"MOBILE_APP\"",
                 payload
        );

        assertTrue(result);
    }

    @Test
    void testComplexExpression() {

        String json = """
        {
          "order": {
            "amount": 550000,
            "items": [
              { "group": "OLI" },
              { "group": "SERVICE" }
            ]
          },
          "customer": {
            "tier": "PREFERRED"
          },
          "additionalInfo": {
            "channel": "MOBILE_APP"
          }
        }
        """;

        Map<String, Object> payload = jsonUtils.fromJson(json);

        String expr = """
            order.amount > 300000 &&
            order.items.exists(i, i.group == "OLI") &&
            customer.tier == "PREFERRED" &&
            additionalInfo.channel == "MOBILE_APP"
        """;
        boolean result = ruleEngine.evalBoolean(expr, payload);
        assertTrue(result);
    }
}

