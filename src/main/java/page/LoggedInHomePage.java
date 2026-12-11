package page;

import java.util.List;

import constant.LoggedInHomePageConstants;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;
import setup.DriverFactory;

public class LoggedInHomePage extends BasePage<LoggedInHomePage> {

    @FindBy(xpath = LoggedInHomePageConstants.FEATURED_ITEMS_LOCATOR)
    List<WebElement> featuredItems;

    @FindBy(xpath = LoggedInHomePageConstants.CONTINUE_SHOPPING_BUTTON_LOCATOR)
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
        clickButton(continueShoppingButton);
    }

    public void clickFeaturedItemsAddToCardButtons(final List<ProductComponent> products) {
        for (ProductComponent product : products) {
            clickButton(product.getAddToCartButton());
            clickContinueShoppingButton();
        }
    }
}
