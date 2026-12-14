package page;

import java.time.Duration;
import java.util.List;

import constant.LoggedInHomePageConstants;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import setup.DriverFactory;

public class LoggedInHomePage extends BasePage<LoggedInHomePage> {

    @FindBy(xpath = LoggedInHomePageConstants.FEATURED_ITEMS_LOCATOR)
    List<WebElement> featuredItems;

    @FindBy(css = LoggedInHomePageConstants.CONTINUE_SHOPPING_BUTTON_LOCATOR)
    WebElement continueShoppingButton;

    private final Header header;

    LoggedInHomePage() {
        super(DriverFactory.getDriver());
        header = new Header(DriverFactory.getDriver());
    }

    public Header getHeader() {
        return header;
    }

    public List<ProductComponent> getFeaturedItems(final int itemsCount) {
        List<WebElement> products = List.copyOf(featuredItems);
        Assert.assertTrue(itemsCount >= 0 && products.size() >= itemsCount,
                "Requested " + itemsCount + " featured products, available: " + products.size());
        return products.subList(0, itemsCount).stream().map(ProductComponent::new).toList();
    }

    void clickContinueShoppingButton() {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(continueShoppingButton)).click();
        wait.until(ExpectedConditions.invisibilityOf(continueShoppingButton));
    }

    public void clickFeaturedItemsAddToCardButtons(final List<ProductComponent> products) {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(5));
        wait.ignoring(ElementClickInterceptedException.class);
        for (ProductComponent product : products) {
            WebElement button = waitForElementToBeDisplayed(product.getAddToCartButton());
            wait.until(driver -> {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center', inline: 'nearest', behavior: 'instant'})", button);
                button.click();
                return true;
            });
            clickContinueShoppingButton();
        }
    }
}
