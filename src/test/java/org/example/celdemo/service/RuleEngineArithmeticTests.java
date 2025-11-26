package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineArithmeticTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void subtract() {
        String json = """
        {
          "order": { "amount": 350000 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("(order.amount - 50000) >= 300000", p));
    }

    @Test
    void multiplyAndDivide() {
        String json = """
        {
          "order": { "items": [ { "qty": 2, "amount": 60000 } ] }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items[0].qty * order.items[0].amount > 100000", p));

        String json2 = """
        {
          "order": { "amount": 600000 }
        }
        """;
        var p2 = jsonUtils.fromJson(json2);
        assertTrue(ruleEngine.evalBoolean("(order.amount / 2) > 100000", p2));
    }

}
