package setup;

import java.io.File;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import util.Helper;

public class DriverFactory {
    private static final ThreadLocal<WebDriver> drivers = new ThreadLocal<>();
    private static final int LAST_CHROME_WITH_MANIFEST_V2 = 138;

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = drivers.get();
        if (driver != null) {
            try {
                if (!driver.getWindowHandles().isEmpty()) {
                    return driver;
                }
            } catch (NoSuchSessionException ignored) {
            }
            quitDriver();
        }
        WebDriverManager manager = WebDriverManager.chromedriver();
        manager.setup();
        ChromeOptions options = new ChromeOptions();
        File adBlocker = new File("src/main/java/extension/ad_blocker.crx");
        String version = manager.getDownloadedDriverVersion();
        boolean useAdBlocker = adBlocker.isFile() && version != null
                && Integer.parseInt(version.split("\\.")[0]) <= LAST_CHROME_WITH_MANIFEST_V2;
        if (useAdBlocker) {
            options.addExtensions(adBlocker);
        }
        driver = new ChromeDriver(options);
        drivers.set(driver);
        try {
            String originalWindow = driver.getWindowHandle();
            driver.manage().window().maximize();
            if (useAdBlocker) {
                Helper.closeCurrentTabAndSwitchToMain(driver, originalWindow);
            }
            return driver;
        } catch (RuntimeException e) {
            try {
                quitDriver();
            } catch (RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    public static void quitDriver() {
        WebDriver driver = drivers.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } catch (NoSuchSessionException ignored) {
        } finally {
            drivers.remove();
        }
    }
}
