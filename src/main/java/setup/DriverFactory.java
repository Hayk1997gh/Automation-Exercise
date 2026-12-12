package setup;

import java.util.List;
import java.util.Map;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class DriverFactory {
    private static final ThreadLocal<WebDriver> drivers = new ThreadLocal<>();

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
        WebDriverManager.chromedriver().setup();
        ChromeDriver chrome = new ChromeDriver();
        drivers.set(chrome);
        try {
            // Block the AdSense loader before the first page can register a vignette.
            chrome.executeCdpCommand("Network.enable", Map.of());
            chrome.executeCdpCommand("Network.setBlockedURLs", Map.of("urls",
                    List.of("https://pagead2.googlesyndication.com/*")));
            chrome.manage().window().maximize();
            return chrome;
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
