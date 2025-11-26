package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineErrorTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void compileError() {
        String json = """
        {
          "order": { "amount": 100 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertThrows(RuntimeException.class, () -> ruleEngine.evalBoolean("order.amount >> 2", p));
    }

    @Test
    void unknownVariable() {
        String json = """
        {
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertThrows(RuntimeException.class, () -> ruleEngine.evalBoolean("unknownField == 1", p));
    }

    @Test
    void invalidSyntax() {
        String json = """
        {
          "order": { "amount": 20000 }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertThrows(RuntimeException.class, () -> ruleEngine.evalBoolean("order.amount === 20000", p));
    }
}
