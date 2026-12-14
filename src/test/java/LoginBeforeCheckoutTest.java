import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import page.AccountDeletedPage;
import page.CartPage;
import page.CheckoutPage;
import page.LoggedInHomePage;
import page.LoggedOutHomePage;
import page.LoginSignupPage;
import page.OrderItem;
import page.PaymentPage;
import page.ProductComponent;
import setup.BaseTest;
import util.AccountApi;

public class LoginBeforeCheckoutTest extends BaseTest {

    LoggedOutHomePage loggedOutHomePage;
    LoggedInHomePage loggedInHomePage;
    LoginSignupPage loginSignUpPage;
    CartPage cartPage;
    CheckoutPage checkoutPage;
    PaymentPage paymentPage;
    AccountDeletedPage accountDeletedPage;

    List<String> expectedAddress = List.of(
            "Mr. Tester Automation",
            "ABC Corporation",
            "123 Main Street",
            "Apartment 456",
            "Los Angeles California 90001",
            "United States",
            "+1 555-123-4567"
    );

    @BeforeClass(description = "Register User")
    public void registerUser() {
        account = new AccountApi();
        account.createAccount(Map.ofEntries(
                Map.entry("name", "Tester"),
                Map.entry("title", "Mr"),
                Map.entry("birth_date", "14"),
                Map.entry("birth_month", "8"),
                Map.entry("birth_year", "1997"),
                Map.entry("firstname", "Tester"),
                Map.entry("lastname", "Automation"),
                Map.entry("company", "ABC Corporation"),
                Map.entry("address1", "123 Main Street"),
                Map.entry("address2", "Apartment 456"),
                Map.entry("country", "United States"),
                Map.entry("state", "California"),
                Map.entry("city", "Los Angeles"),
                Map.entry("zipcode", "90001"),
                Map.entry("mobile_number", "+1 555-123-4567")
        ));
    }

    @Test(description = "Test Case 16: Place Order: Login before Checkout")
    public void loginBeforeCheckoutTest() {
        loggedOutHomePage = new LoggedOutHomePage().open(LoggedOutHomePage.class);
        loginSignUpPage = loggedOutHomePage.getHeader().clickLoginSignUpButton();

        loginSignUpPage.fillLoginEmailField(account.getEmail());
        loginSignUpPage.fillLoginPasswordField(account.getPassword());

        loggedInHomePage = loginSignUpPage.clickLoginButton();

        Assert.assertEquals(loggedInHomePage.getHeader().getLoggedInAsTitle().getText(), "Logged in as Tester");

        List<ProductComponent> products = loggedInHomePage.getFeaturedItems(3);
        List<OrderItem> expectedItems = products.stream()
                .map(product -> new OrderItem(product.getDescription().getDomProperty("textContent").strip(),
                        product.getPrice().getText()))
                .toList();

        loggedInHomePage.clickFeaturedItemsAddToCardButtons(products);

        cartPage = loggedInHomePage.getHeader().clickCartButton();

        Assert.assertTrue(cartPage.getCurrentUrl().endsWith("/view_cart"));

        checkoutPage = cartPage.clickProceedToCheckoutButton();

        List<String> actualDeliveryAddress = checkoutPage.getDeliveryAddressItems();
        List<String> actualBillingAddress = checkoutPage.getBillingAddressItems();

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(actualDeliveryAddress, expectedAddress);
        softAssert.assertEquals(actualBillingAddress, expectedAddress);

        softAssert.assertEqualsNoOrder(checkoutPage.getOrderItems().toArray(), expectedItems.toArray(),
                "Checkout descriptions and prices");

        checkoutPage.fillCommentField("Adding products");

        paymentPage = checkoutPage.clickPlaceOrderButton();

        YearMonth expiration = YearMonth.now().plusYears(2);
        paymentPage.enterPaymentDetails("John Doe", "4242 4242 4242 4242", "123",
                expiration.format(DateTimeFormatter.ofPattern("MM")), String.valueOf(expiration.getYear()));

        paymentPage.clickPayAndConfirmOrderButtonButton();

        Assert.assertEquals(paymentPage.getCongratsDesc().getText(), "Congratulations! Your order has been confirmed!");

        accountDeletedPage = paymentPage.getHeader().clickDeleteAccountButton();

        Assert.assertEquals(accountDeletedPage.getAccountDeletedTitle().getText(), "ACCOUNT DELETED!");

        account = null;
        accountDeletedPage.clickContinueButton();

        softAssert.assertAll();
    }
}
