package api.client;

import common.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Pusat pembuatan {@link RequestSpecification}.
 *
 * <p>Header {@code app-id} wajib dikirim pada setiap request DummyAPI.
 * Dipisah menjadi dua factory supaya skenario negatif (tanpa app-id)
 * tetap memakai konfigurasi base URI yang sama.
 */
public final class ApiSpecFactory {

    private static final String BASE_URL = ConfigReader.get("api.base.url");
    private static final String APP_ID = ConfigReader.get("api.app.id");
    private static final int TIMEOUT_MS = ConfigReader.getInt("api.timeout.ms");

    private ApiSpecFactory() {
        // utility class
    }

    /** Spec standar: sudah membawa app-id yang valid. */
    public static RequestSpecification authorized() {
        return baseBuilder()
                .addHeader("app-id", APP_ID)
                .build();
    }

    /** Spec tanpa app-id, dipakai untuk menguji proteksi endpoint. */
    public static RequestSpecification withoutAppId() {
        return baseBuilder().build();
    }

    /** Spec dengan app-id yang sengaja dibuat salah. */
    public static RequestSpecification withAppId(String appId) {
        return baseBuilder()
                .addHeader("app-id", appId)
                .build();
    }

    private static RequestSpecBuilder baseBuilder() {
        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_MS)
                        .setParam("http.socket.timeout", TIMEOUT_MS));

        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setAccept(ContentType.JSON)
                .setConfig(config);
        // Catatan: request/response sengaja tidak di-log otomatis supaya output CI
        // tetap bersih. Ketika skenario gagal, ApiHooks melampirkan response
        // lengkap ke dalam Cucumber report.
    }
}
