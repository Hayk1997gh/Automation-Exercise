package setup;

import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import util.AccountApi;

public class BaseTest {
    protected AccountApi account;

    @AfterMethod(alwaysRun = true)
    public void cleanUpAccount() {
        if (account != null) {
            account.deleteAccount();
            account = null;
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        try {
            cleanUpAccount();
        } finally {
            DriverFactory.quitDriver();
        }
    }
}
