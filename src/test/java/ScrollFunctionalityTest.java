import java.time.Duration;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import page.LoggedOutHomePage;
import setup.BaseTest;
import setup.DriverFactory;
import util.Helper;

public class ScrollFunctionalityTest extends BaseTest {

    LoggedOutHomePage loggedOutHomePage;

    @Test(description = "Test Case 25: Verify Scroll Up using 'Arrow' button and Scroll Down functionality")
    public void searchProductTest() {
        loggedOutHomePage = new LoggedOutHomePage().open(LoggedOutHomePage.class);

        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(5));
        double initialPosition = Helper.getScrollPosition(DriverFactory.getDriver());
        Helper.scrollToElement(loggedOutHomePage.getFooter().getFooterElement());

        wait.withMessage("Expected the page to scroll down").until(driver ->
                Helper.getScrollPosition(driver) > initialPosition);
        wait.withMessage("Expected Subscription inside the viewport").until(driver ->
                Helper.isInViewport(driver, loggedOutHomePage.getFooter().getSubscriptionTitle()));

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(
                loggedOutHomePage.getFooter().getSubscriptionTitle().getText(),
                "SUBSCRIPTION",
                String.format(
                        "Element text is %s instead of %s",
                        loggedOutHomePage.getFooter().getSubscriptionTitle().getText(),
                        "SUBSCRIPTION"
                )
        );

        loggedOutHomePage.getFooter().clickScrollUpIcon();

        wait.withMessage("Expected the scroll-up arrow to return to the top").until(driver ->
                Helper.getScrollPosition(driver) == 0);
        wait.withMessage("Expected the home page description inside the viewport").until(driver ->
                Helper.isInViewport(driver, loggedOutHomePage.getAutomationExerciseDescription()));

        softAssert.assertEquals(
                loggedOutHomePage.getAutomationExerciseDescription().getText(),
                "Full-Fledged practice website for Automation Engineers",
                String.format(
                        "Element text is %s instead of %s",
                        loggedOutHomePage.getAutomationExerciseDescription().getText(),
                        "Full-Fledged practice website for Automation Engineers"
                )
        );
        softAssert.assertAll();
    }
}
