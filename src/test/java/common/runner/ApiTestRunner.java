package common.runner;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Runner JUnit 5 untuk seluruh feature API.
 *
 * <p>Runner ini disediakan agar skenario bisa dijalankan langsung dari IDE
 * (tombol Run di IntelliJ). Untuk eksekusi resmi lewat terminal maupun CI,
 * gunakan gradle task <b>{@code ./gradlew cucumberApi}</b>.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/api")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "api")
@ConfigurationParameter(key = Constants.FILTER_TAGS_PROPERTY_NAME, value = "@api")
@ConfigurationParameter(
        key = Constants.PLUGIN_PROPERTY_NAME,
        value = "pretty,"
                + "html:build/reports/cucumber/api/index.html,"
                + "json:build/reports/cucumber/api/cucumber.json"
)
public class ApiTestRunner {
    // Kelas sengaja dibiarkan kosong: seluruh konfigurasi ada pada anotasi.
}
