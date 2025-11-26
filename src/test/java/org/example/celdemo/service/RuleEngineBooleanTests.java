package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineBooleanTests {

    @Autowired
    private RuleEngineService ruleEngine;


    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void booleanEquality() {
        String json = """
        {
          "additionalInfo": { "firstTransaction": true }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.firstTransaction == true", p));
    }

    @Test
    void booleanLogicWithNot() {
        String json = """
        {
          "additionalInfo": { "channel": "MOBILE_APP" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("!(additionalInfo.channel == \"WEB\")", p));
    }
}
