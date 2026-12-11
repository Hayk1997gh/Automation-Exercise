package page;

import java.util.ArrayList;
import java.util.List;

import constant.CheckoutPageConstants;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import setup.DriverFactory;

public class CheckoutPage extends BasePage<CheckoutPage> {

    @FindBy(xpath = CheckoutPageConstants.DELIVERY_ADDRESS_ITEMS_LOCATOR)
    List<WebElement> deliveryAddressItems;

    @FindBy(xpath = CheckoutPageConstants.BILLING_ADDRESS_ITEMS_LOCATOR)
    List<WebElement> billingAddressItems;

    @FindBy(xpath = CheckoutPageConstants.ORDER_ROWS_LOCATOR)
    List<WebElement> orderRows;

    @FindBy(xpath = CheckoutPageConstants.COMMENT_FIELD_LOCATOR)
    WebElement commentField;

    @FindBy(xpath = CheckoutPageConstants.PLACE_ORDER_BUTTON)
    WebElement placeOrderButton;

    CheckoutPage() {
        super(DriverFactory.getDriver());
    }

    public List<String> getDeliveryAddressItems() {
        List<String> deliveryAddressItemsTexts = new ArrayList<>();
        for (WebElement deliveryItemAddress : deliveryAddressItems) {
            deliveryAddressItemsTexts.add(deliveryItemAddress.getText());
        }
        return deliveryAddressItemsTexts;
    }

    public List<String> getBillingAddressItems() {
        List<String> billingAddressItemsTexts = new ArrayList<>();
        for (WebElement billingItemAddress : billingAddressItems) {
            billingAddressItemsTexts.add(billingItemAddress.getText());
        }
        return billingAddressItemsTexts;
    }

    public List<OrderItem> getOrderItems() {
        List<OrderItem> items = new ArrayList<>();
        for (WebElement row : orderRows) {
            String description = row.findElement(By.xpath(CheckoutPageConstants.ORDER_DESCRIPTION_LOCATOR)).getText();
            String price = row.findElement(By.xpath(CheckoutPageConstants.ORDER_PRICE_LOCATOR)).getText();
            items.add(new OrderItem(description, price));
        }
        return items;
    }

    public void fillCommentField(final String comment) {
        fillTheField(commentField, comment);
    }

    public PaymentPage clickPlaceOrderButton() {
        clickButton(placeOrderButton);
        return new PaymentPage();
    }
}
