package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineListTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void existsSimple() {
        String json = """
        {
          "order": { "items": [ { "group": "OLI" } ] }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.exists(i, i.group == \"OLI\")", p));
    }

    @Test
    void existsCompound() {
        String json = """
        {
          "order": {
            "items": [
              { "group": "SERVICE", "amount": 150000 },
              { "group": "SERVICE", "amount": 200000 }
            ]
          }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.exists(i, i.group == \"SERVICE\" && i.amount > 100000)", p));
    }

    @Test
    void sizeAndAll() {
        String json = """
        {
          "order": { "items": [1,2,3] }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.size() >= 3", p));

        String json2 = """
        {
          "order": { "items": [ { "amount": 100 }, { "amount": 200 } ] }
        }
        """;
        var p2 = jsonUtils.fromJson(json2);
        assertTrue(ruleEngine.evalBoolean("order.items.all(i, i.amount > 0)", p2));
    }
}
