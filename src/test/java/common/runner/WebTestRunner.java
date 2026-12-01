package common.runner;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Runner JUnit 5 untuk seluruh feature Web UI.
 *
 * <p>Runner ini disediakan agar skenario bisa dijalankan langsung dari IDE
 * (tombol Run di IntelliJ). Untuk eksekusi resmi lewat terminal maupun CI,
 * gunakan gradle task <b>{@code ./gradlew cucumberWeb}</b>.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/web")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "web")
@ConfigurationParameter(key = Constants.FILTER_TAGS_PROPERTY_NAME, value = "@web")
@ConfigurationParameter(
        key = Constants.PLUGIN_PROPERTY_NAME,
        value = "pretty,"
                + "html:build/reports/cucumber/web/index.html,"
                + "json:build/reports/cucumber/web/cucumber.json"
)
public class WebTestRunner {
    // Kelas sengaja dibiarkan kosong: seluruh konfigurasi ada pada anotasi.
}
