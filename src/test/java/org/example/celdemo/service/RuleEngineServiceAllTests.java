package org.example.celdemo.service;

import org.example.celdemo.CelDemoApplication;
import org.example.celdemo.utils.JsonUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = CelDemoApplication.class)
class RuleEngineServiceAllTests {

    @Autowired
    private RuleEngineService ruleEngine;

    @Autowired
    private JsonUtils jsonUtils;

    // ---------- A. Equality & Inequality ----------

    @Test
    void A1_stringEquality() {
        String json = "{\"customer\": {\"tier\": \"PREFERRED\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier == \"PREFERRED\"", payload));
    }

    @Test
    void A2_stringInequality() {
        String json = "{\"customer\": {\"tier\": \"PREFERRED\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier != \"CLASSIC\"", payload));
    }

    @Test
    void A3_numberEquality() {
        String json = "{\"order\": {\"items\": [ {\"qty\": 1} ]}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items[0].qty == 1", payload));
    }

    @Test
    void A4_booleanEquality() {
        String json = "{\"additionalInfo\": {\"firstTransaction\": true}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.firstTransaction == true", payload));
    }

    // ---------- B. Relational Operators ----------

    @Test
    void B1_greaterThan() {
        String json = "{\"order\": {\"amount\": 600000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount > 500000", payload));
    }

    @Test
    void B2_greaterThanOrEqual() {
        String json = "{\"order\": {\"amount\": 300000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount >= 300000", payload));
    }

    @Test
    void B3_lessThan() {
        String json = "{\"order\": {\"amount\": 900000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount < 1000000", payload));
    }

    @Test
    void B4_lessThanOrEqual() {
        String json = "{\"order\": {\"amount\": 550000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.amount <= 550000", payload));
    }

    // ---------- C. Logical Operators ----------

    @Test
    void C1_andOperator() {
        String json = "{\"customer\": {\"tier\": \"PREFERRED\"}, \"order\": {\"amount\": 300000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier == \"PREFERRED\" && order.amount > 200000", payload));
    }

    @Test
    void C2_orOperator() {
        String json = "{\"customer\": {\"tier\": \"GOLD\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("customer.tier == \"PREFERRED\" || customer.tier == \"GOLD\"", payload));
    }

    @Test
    void C3_notOperator() {
        String json = "{\"additionalInfo\": {\"channel\": \"MOBILE_APP\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("!(additionalInfo.channel == \"WEB\")", payload));
    }

    @Test
    void C4_complexLogic() {
        String json = "{\n" +
                "  \"order\": { \"amount\": 350000 },\n" +
                "  \"customer\": { \"tier\": \"PREFERRED\" },\n" +
                "  \"additionalInfo\": { \"channel\": \"WEB\" }\n" +
                "}";
        var payload = jsonUtils.fromJson(json);
        String expr = "(order.amount > 300000 && customer.tier == \"PREFERRED\") || additionalInfo.channel == \"MOBILE_APP\"";
        assertTrue(ruleEngine.evalBoolean(expr, payload));
    }

    // ---------- D. List Operators ----------

    @Test
    void D1_existsSimple() {
        String json = "{\"order\": {\"items\": [ {\"group\": \"OLI\"} ]}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.exists(i, i.group == \"OLI\")", payload));
    }

    @Test
    void D2_existsCompound() {
        String json = "{" +
                "  \"order\": {\n" +
                "    \"items\": [\n" +
                "      { \"group\": \"SERVICE\", \"amount\": 150000 },\n" +
                "      { \"group\": \"SERVICE\", \"amount\": 200000 }\n" +
                "    ]\n" +
                "  }\n" +
                "}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.exists(i, i.group == \"SERVICE\" && i.amount > 100000)", payload));
    }

    @Test
    void D3_size() {
        String json = "{\"order\": {\"items\": [1,2,3]}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.size() >= 3", payload));
    }

    @Test
    void D4_all() {
        String json = "{\n" +
                "  \"order\": {\n" +
                "    \"items\": [\n" +
                "      { \"amount\": 100 },\n" +
                "      { \"amount\": 200 }\n" +
                "    ]\n" +
                "  }\n" +
                "}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items.all(i, i.amount > 0)", payload));
    }

    // ---------- E. String Functions ----------

    @Test
    void E1_contains() {
        String json = "{\"additionalInfo\": {\"channel\": \"MOBILE_APP\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel.contains(\"APP\")", payload));
    }

    @Test
    void E2_startsWith() {
        String json = "{\"order\": {\"merchantCode\": \"AHASS_LB01\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.merchantCode.startsWith(\"AHASS\")", payload));
    }

    @Test
    void E3_matchesRegex() {
        String json = "{\"order\": {\"id\": \"ORD-20251120-0001\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.id.matches('^ORD-.*')", payload));
    }

    // ---------- F. Null Safety ----------

    @Test
    void F1_hasExistingField() {
        String json = "{\"order\": {\"amount\": 100}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("has(order.amount)", payload));
    }

    @Test
    void F2_hasMissingField() {
        String json = "{}";
        var payload = jsonUtils.fromJson(json);
        assertFalse(ruleEngine.evalBoolean("has(order.nonExistingField)", payload));
    }

    @Test
    void F3_missingListShouldNotThrow() {
        String json = "{\"order\": {}}";
        var payload = jsonUtils.fromJson(json);
        // If items missing, expression should evaluate to false (no exception)
        boolean ok;
        try {
            ok = ruleEngine.evalBoolean("order.items.size() > 0", payload);
        } catch (RuntimeException e) {
            fail("Expression threw; expected false on missing list: " + e.getMessage());
            return;
        }
        assertFalse(ok);
    }

    @Test
    void F4_missingNestedKey() {
        String json = "{\"additionalInfo\": {}}";
        var payload = jsonUtils.fromJson(json);
        assertFalse(ruleEngine.evalBoolean("has(additionalInfo.deviceId) && additionalInfo.deviceId == \"123\"", payload));
    }

    // ---------- G. Arithmetic Operations ----------

    @Test
    void G1_subtract() {
        String json = "{\"order\": {\"amount\": 350000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("(order.amount - 50000) >= 300000", payload));
    }

    @Test
    void G2_addition() {
        String json = "{\"order\": {\"amount\": 550000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("(order.amount + 10000) == 560000", payload));
    }

    @Test
    void G3_multiplication() {
        String json = "{\"order\": {\"items\": [ {\"qty\": 2, \"amount\": 60000} ]}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("order.items[0].qty * order.items[0].amount > 100000", payload));
    }

    @Test
    void G4_division() {
        String json = "{\"order\": {\"amount\": 600000}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("(order.amount / 2) > 100000", payload));
    }

    // ---------- H. Event Rule Tests ----------

    @Test
    void H1_simpleEvent() {
        String json = "{\"event\": {\"eventCode\": \"ACCOUNT_LINKED\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("event.eventCode == \"ACCOUNT_LINKED\"", payload));
    }

    @Test
    void H2_eventWithCustomer() {
        String json = "{\"event\": {\"eventCode\": \"ACCOUNT_LINKED\"}, \"customer\": {\"tier\": \"PREFERRED\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("event.eventCode == \"ACCOUNT_LINKED\" && customer.tier == \"PREFERRED\"", payload));
    }

    @Test
    void H3_eventWithoutOrder() {
        String json = "{\"event\": {\"eventCode\": \"PROFILE_UPDATED\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean(
                "!has(order.id) && event.eventCode == \"PROFILE_UPDATED\"",
                payload
        ));

    }

    // ---------- I. Root-level additionalInfo Tests ----------

    @Test
    void I1_channelMatch() {
        String json = "{\"additionalInfo\": {\"channel\": \"MOBILE_APP\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel == \"MOBILE_APP\"", payload));
    }

    @Test
    void I2_multiConditionAdditionalInfo() {
        String json = "{\"additionalInfo\": {\"channel\": \"MOBILE_APP\", \"deviceId\": \"A1B2C3\"}}";
        var payload = jsonUtils.fromJson(json);
        assertTrue(ruleEngine.evalBoolean("additionalInfo.channel == \"MOBILE_APP\" && additionalInfo.deviceId == \"A1B2C3\"", payload));
    }

    @Test
    void I3_missingAdditionalInfoKey() {
        String json = "{\"additionalInfo\": {}}";
        var payload = jsonUtils.fromJson(json);
        assertFalse(ruleEngine.evalBoolean("has(additionalInfo.ipAddress) && additionalInfo.ipAddress == \"10.1.1.1\"", payload));
    }

    // ---------- J. Error Handling ----------

    @Test
    void J1_compileError() {
        String json = "{\"order\": {\"amount\": 100}}";
        var payload = jsonUtils.fromJson(json);
        assertThrows(RuntimeException.class, () -> ruleEngine.evalBoolean("order.amount >> 2", payload));
    }

    @Test
    void J2_unknownVariable() {
        String json = "{}";
        var payload = jsonUtils.fromJson(json);
        assertThrows(RuntimeException.class, () -> ruleEngine.evalBoolean("unknownField == 1", payload));
    }

    @Test
    void J3_invalidSyntax() {
        String json = "{\"order\": {\"amount\": 20000}}";
        var payload = jsonUtils.fromJson(json);
        assertThrows(IllegalArgumentException.class, () -> ruleEngine.evalBoolean("order.amount === 20000", payload));
    }
}
