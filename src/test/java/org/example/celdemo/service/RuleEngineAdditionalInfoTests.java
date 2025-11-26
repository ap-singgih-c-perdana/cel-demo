package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineAdditionalInfoTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    @Test
    void channelMatch() {
        String json = """
        {
          "additionalInfo": { "channel": "MOBILE_APP" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel == \"MOBILE_APP\"", p));
    }

    @Test
    void multiCondition() {
        String json = """
        {
          "additionalInfo": { "channel": "MOBILE_APP", "deviceId": "A1B2C3" }
        }
        """;
        var p = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel == \"MOBILE_APP\" && additionalInfo.deviceId == \"A1B2C3\"", p));
    }
}
