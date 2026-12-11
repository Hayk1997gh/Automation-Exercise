package page;

import constant.AccountDeletedPageConstants;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class AccountDeletedPage extends AccountBasePage<AccountDeletedPage> {

    @FindBy(xpath = AccountDeletedPageConstants.ACCOUNT_DELETED_TITLE_LOCATOR)
    WebElement accountDeletedTitle;

    public LoggedOutHomePage clickContinueButton() {
        clickContinue();
        return new LoggedOutHomePage();
    }

    public WebElement getAccountDeletedTitle() {
        return waitForElementToBeDisplayed(accountDeletedTitle);
    }
}
