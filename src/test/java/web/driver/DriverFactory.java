package web.driver;

import common.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Pengelola siklus hidup {@link WebDriver}.
 *
 * <p>Driver disimpan dalam {@link ThreadLocal} supaya framework siap
 * dijalankan paralel tanpa dua skenario saling berebut browser.
 *
 * <p>Binary chromedriver di-resolve otomatis oleh <b>Selenium Manager</b>
 * (bawaan Selenium 4.6+), jadi tidak perlu dependency tambahan maupun
 * menaruh chromedriver secara manual - termasuk saat jalan di GitHub Actions.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
        // utility class
    }

    public static void initDriver() {
        if (DRIVER.get() != null) {
            return;
        }
        WebDriver driver = new ChromeDriver(buildChromeOptions());
        driver.manage().window().setSize(parseWindowSize());
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver belum diinisialisasi. Pastikan WebHooks.setUp() dijalankan lebih dulu.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }

    private static ChromeOptions buildChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigReader.getBoolean("web.headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + ConfigReader.get("web.window.size"));
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");               // dibutuhkan container CI
        options.addArguments("--disable-dev-shm-usage");    // hindari crash karena /dev/shm kecil di CI
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-blink-features=AutomationControlled");
        return options;
    }

    private static Dimension parseWindowSize() {
        String[] parts = ConfigReader.get("web.window.size").split(",");
        return new Dimension(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
    }
}
