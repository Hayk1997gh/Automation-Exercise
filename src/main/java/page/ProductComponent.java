package page;

import constant.LoggedInHomePageConstants;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ProductComponent {

    @FindBy(xpath = LoggedInHomePageConstants.PRODUCT_DESCRIPTION_LOCATOR)
    WebElement description;

    @FindBy(xpath = LoggedInHomePageConstants.PRODUCT_PRICE_LOCATOR)
    WebElement price;

    @FindBy(xpath = LoggedInHomePageConstants.PRODUCT_ADD_TO_CART_LOCATOR)
    WebElement addToCartButton;

    ProductComponent(final WebElement container) {
        PageFactory.initElements(container, this);
    }

    public WebElement getDescription() {
        return description;
    }

    public WebElement getPrice() {
        return price;
    }

    public WebElement getAddToCartButton() {
        return addToCartButton;
    }
}
