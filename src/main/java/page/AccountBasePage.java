package page;

import constant.AccountBasePageConstants;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import setup.DriverFactory;

public abstract class AccountBasePage<T extends AccountBasePage<T>> extends BasePage<T> {

    @FindBy(xpath = AccountBasePageConstants.CONTINUE_BUTTON_LOCATOR)
    WebElement continueButton;

    AccountBasePage() {
        super(DriverFactory.getDriver());
    }

    protected void clickContinue() {
        clickButton(continueButton);
    }
}
