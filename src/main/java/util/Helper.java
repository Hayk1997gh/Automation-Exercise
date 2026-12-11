package util;

import java.util.HashSet;
import java.util.Set;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import setup.DriverFactory;

public class Helper {

    public static void scrollToElement(final WebElement element) {
        new Actions(DriverFactory.getDriver())
                .scrollToElement(element)
                .perform();
    }

    public static double getScrollPosition(final WebDriver driver) {
        return ((Number) ((JavascriptExecutor) driver).executeScript("return window.scrollY")).doubleValue();
    }

    public static boolean isInViewport(final WebDriver driver, final WebElement element) {
        return (boolean) ((JavascriptExecutor) driver).executeScript("""
                const rect = arguments[0].getBoundingClientRect();
                return rect.width > 0 && rect.height > 0 && rect.top >= 0 && rect.left >= 0
                    && rect.bottom <= window.innerHeight && rect.right <= window.innerWidth;
                """, element);
    }

    public static void closeCurrentTabAndSwitchToMain(final WebDriver driver, final String originalWindow) {
        Set<String> otherWindows = new HashSet<>(driver.getWindowHandles());
        otherWindows.remove(originalWindow);
        if (otherWindows.isEmpty()) {
            return;
        }
        try {
            for (String handle : otherWindows) {
                try {
                    driver.switchTo().window(handle);
                    String url = driver.getCurrentUrl();
                    if (url.matches("https://getadblock\\.com/(?:[a-z]{2}(?:-[A-Za-z]{2})?/)?installed/?(?:[?#].*)?")
                            || url.startsWith("chrome-extension://gighmmpiobklfepjocnamgkkbiglidom/")) {
                        driver.close();
                    }
                } catch (NoSuchWindowException ignored) {
                }
            }
        } finally {
            driver.switchTo().window(originalWindow);
        }
    }
}
