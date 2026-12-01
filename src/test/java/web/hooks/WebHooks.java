package web.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import web.driver.DriverFactory;

/**
 * Hook khusus skenario Web UI.
 *
 * <p>Browser dibuat baru di setiap skenario (bukan sekali untuk semua),
 * supaya tiap skenario berangkat dari session bersih: tidak ada sisa login
 * maupun sisa isi keranjang dari skenario sebelumnya.
 */
public class WebHooks {

    @Before("@web")
    public void setUp() {
        DriverFactory.initDriver();
    }

    @After("@web")
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver())
                        .getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Screenshot kegagalan - " + scenario.getName());
            }
        } catch (Exception e) {
            scenario.log("Gagal mengambil screenshot: " + e.getMessage());
        } finally {
            // Browser wajib ditutup apa pun hasil skenarionya, supaya tidak
            // ada proses chromedriver yang menggantung di CI.
            DriverFactory.quitDriver();
        }
    }
}
