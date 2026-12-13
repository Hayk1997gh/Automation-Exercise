package page;

import static setup.DriverFactory.getDriver;

import constant.LoggedOutHomePageConstants;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;

public class LoggedOutHomePage extends BasePage<LoggedOutHomePage> {

    @FindBy(id = LoggedOutHomePageConstants.HOME_CAROUSEL_LOCATOR)
    WebElement homeCarousel;

    @FindBy(xpath = LoggedOutHomePageConstants.AUTOMATION_EXERCISE_DESC_TITLE_LOCATOR)
    WebElement automationExerciseDescription;

    private final Header header;
    private final Footer footer;

    public LoggedOutHomePage() {
        super(getDriver());
        header = new Header(getDriver());
        footer = new Footer(getDriver());
    }

    public WebElement getAutomationExerciseDescription() {
        return waitForElementToBeDisplayed(automationExerciseDescription);
    }

    @Override
    protected void isLoaded() {
        Assert.assertEquals(getCurrentUrl(), BASE_URL, "Expected the home page URL");
        try {
            waitForElementToBeDisplayed(homeCarousel);
        } catch (TimeoutException e) {
            throw new AssertionError("The home page carousel is not visible. Page title: " + getDriver().getTitle(), e);
        }
    }

    public Header getHeader() {
        return this.header;
    }

    public Footer getFooter() {
        return this.footer;
    }
}
