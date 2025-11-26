package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineNumberTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void greaterThan() {
        String json = """
        {
          "order": { "amount": 600000 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount > 500000", p));
    }

    @Test
    void greaterOrEqual() {
        String json = """
        {
          "order": { "amount": 300000 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount >= 300000", p));
    }

    @Test
    void lessThan() {
        String json = """
        {
          "order": { "amount": 900000.0 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount < 1000000.0", p));
    }

    @Test
    void numberEqualityIndex() {
        String json = """
        {
          "order": { "items": [ { "qty": 1 } ] }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items[0].qty == 1", p));
    }
}
