package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineNullSafetyTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void hasExistingField() {
        String json = """
        {
          "order": { "amount": 100 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("has(order.amount)", p));
    }

    @Test
    void hasMissingField() {
        String json = """
        {
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertFalse(ruleEngine.evalBoolean("has(order.nonExistingField)", p));
    }

    @Test
    void missingListShouldNotThrow() {
        String json = """
        {
          "order": { }
        }
        """;
        var p = jsonUtils.fromJson(json);
        boolean ok;
        try {
            ok = ruleEngine.evalBoolean("order.items.size() > 0", p);
        } catch (RuntimeException e) {
            fail("Expression threw; expected false on missing list: " + e.getMessage());
            return;
        }
        assertFalse(ok);
    }
}
