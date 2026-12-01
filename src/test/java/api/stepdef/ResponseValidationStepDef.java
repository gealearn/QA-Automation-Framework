package api.stepdef;

import api.context.ApiContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

import java.util.List;
import java.util.Map;

/**
 * Kumpulan step validasi response yang dipakai ulang oleh seluruh feature API.
 * Dipisah dari step "aksi" supaya satu step validasi cukup ditulis sekali
 * dan bisa dipakai untuk resource apa pun.
 *
 * <p>Teknik validasi response yang didemokan di kelas ini:
 * <ul>
 *     <li>Status code</li>
 *     <li>Nilai field pada body (JsonPath)</li>
 *     <li>Struktur body lewat JSON Schema</li>
 *     <li>Response header</li>
 *     <li>Response time (SLA)</li>
 *     <li>Jumlah elemen dan atribut pada array</li>
 * </ul>
 */
public class ResponseValidationStepDef {

    private final ApiContext context;

    /** Di-inject otomatis oleh PicoContainer, satu instance per skenario. */
    public ResponseValidationStepDef(ApiContext context) {
        this.context = context;
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expected) {
        Response response = context.getResponse();
        Assertions.assertEquals(expected, response.getStatusCode(),
                "Status code tidak sesuai. Body: " + response.asString());
    }

    @And("the response field {string} should be {string}")
    public void theResponseFieldShouldBe(String path, String expected) {
        Object actual = context.getResponse().jsonPath().get(path);
        Assertions.assertNotNull(actual, "Field '" + path + "' tidak ada pada response");
        Assertions.assertEquals(expected, String.valueOf(actual),
                "Nilai field '" + path + "' tidak sesuai");
    }

    @And("the response field {string} should contain {string}")
    public void theResponseFieldShouldContain(String path, String expectedFragment) {
        Object actual = context.getResponse().jsonPath().get(path);
        Assertions.assertNotNull(actual, "Field '" + path + "' tidak ada pada response");
        Assertions.assertTrue(String.valueOf(actual).contains(expectedFragment),
                "Field '" + path + "' = '" + actual + "' tidak mengandung '" + expectedFragment + "'");
    }

    @And("the response should have field {string}")
    public void theResponseShouldHaveField(String path) {
        Object actual = context.getResponse().jsonPath().get(path);
        Assertions.assertNotNull(actual, "Field '" + path + "' seharusnya ada pada response");
    }

    @And("the response should not have field {string}")
    public void theResponseShouldNotHaveField(String path) {
        Object actual = context.getResponse().jsonPath().get(path);
        Assertions.assertNull(actual, "Field '" + path + "' seharusnya tidak ada pada response");
    }

    @And("the response should match json schema {string}")
    public void theResponseShouldMatchJsonSchema(String schemaFile) {
        context.getResponse()
                .then()
                .assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    @And("the response header {string} should contain {string}")
    public void theResponseHeaderShouldContain(String header, String expectedFragment) {
        String actual = context.getResponse().getHeader(header);
        Assertions.assertNotNull(actual, "Header '" + header + "' tidak ada pada response");
        Assertions.assertTrue(actual.contains(expectedFragment),
                "Header '" + header + "' = '" + actual + "' tidak mengandung '" + expectedFragment + "'");
    }

    @And("the response time should be less than {long} ms")
    public void theResponseTimeShouldBeLessThan(long maxMillis) {
        long actual = context.getResponse().getTime();
        Assertions.assertTrue(actual < maxMillis,
                "Response time " + actual + " ms melebihi batas " + maxMillis + " ms");
    }

    @And("the field {string} should contain {int} items")
    public void theFieldShouldContainItems(String path, int expected) {
        Assertions.assertEquals(expected, sizeOf(path),
                "Jumlah elemen pada '" + path + "' tidak sesuai");
    }

    @And("the field {string} should contain at least {int} items")
    public void theFieldShouldContainAtLeastItems(String path, int min) {
        int actual = sizeOf(path);
        Assertions.assertTrue(actual >= min,
                "Jumlah elemen pada '" + path + "' = " + actual + ", minimal seharusnya " + min);
    }

    @And("every item in field {string} should have attribute {string}")
    public void everyItemInFieldShouldHaveAttribute(String path, String attribute) {
        JsonPath json = context.getResponse().jsonPath();
        List<Map<String, Object>> items = json.getList(path);
        Assertions.assertNotNull(items, "Field '" + path + "' bukan array atau tidak ada");
        Assertions.assertFalse(items.isEmpty(), "List '" + path + "' kosong, tidak ada yang bisa divalidasi");
        for (int i = 0; i < items.size(); i++) {
            Assertions.assertTrue(items.get(i).containsKey(attribute),
                    "Item ke-" + i + " pada '" + path + "' tidak punya atribut '" + attribute + "'");
        }
    }

    private int sizeOf(String path) {
        List<?> list = context.getResponse().jsonPath().getList(path);
        Assertions.assertNotNull(list, "Field '" + path + "' bukan array atau tidak ada");
        return list.size();
    }
}
