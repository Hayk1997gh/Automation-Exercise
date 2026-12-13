import org.testng.Assert;
import org.testng.annotations.Test;
import page.AccountCreatedPage;
import page.AccountDeletedPage;
import page.LoggedInHomePage;
import page.LoggedOutHomePage;
import page.LoginSignupPage;
import page.SignupPage;
import setup.BaseTest;
import util.AccountApi;

public class RegisterUserTest extends BaseTest {

    LoggedOutHomePage loggedOutHomePage;
    LoggedInHomePage loggedInHomePage;
    LoginSignupPage loginSignUpPage;
    SignupPage signupPage;
    AccountCreatedPage accountCreatedPage;
    AccountDeletedPage accountDeletedPage;

    @Test(description = "Test Case 1: Register User")
    public void registerUserTest() {
        loggedOutHomePage = new LoggedOutHomePage().open(LoggedOutHomePage.class);

        loginSignUpPage = loggedOutHomePage.getHeader().clickLoginSignUpButton();

        Assert.assertEquals(loginSignUpPage.getNewUserSignUpTitle().getText(), "New User Signup!");

        AccountApi newAccount = new AccountApi();
        loginSignUpPage.fillNameField("Tester");
        loginSignUpPage.fillEmailField(newAccount.getEmail());

        signupPage = loginSignUpPage.clickSignupButton();

        Assert.assertEquals(signupPage.getEnterAccountInfoTitle().getText(), "ENTER ACCOUNT INFORMATION");

        signupPage.fillAccountInformation("male", newAccount.getPassword(), 14, 8, 1997);

        signupPage.fillAddressInformation(
                "Tester",
                "Automation",
                "ABC Corporation",
                "123 Main Street",
                "Apartment 456",
                "United States",
                "California",
                "Los Angeles",
                "90001",
                "+1 555-123-4567"
        );

        account = newAccount;
        accountCreatedPage = signupPage.clickCreateAccountButton();

        Assert.assertEquals(accountCreatedPage.getAccountCreatedTitle().getText(), "ACCOUNT CREATED!");

        loggedInHomePage = accountCreatedPage.clickContinueButton();

        Assert.assertEquals(loggedInHomePage.getHeader().getLoggedInAsTitle().getText(), "Logged in as Tester");

        accountDeletedPage = loggedInHomePage.getHeader().clickDeleteAccountButton();

        Assert.assertEquals(accountDeletedPage.getAccountDeletedTitle().getText(), "ACCOUNT DELETED!");

        account = null;
        accountDeletedPage.clickContinueButton();
    }
}
