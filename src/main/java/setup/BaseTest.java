package setup;

import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import util.AccountApi;

public class BaseTest {
    protected AccountApi account;

    @AfterMethod(alwaysRun = true)
    public void cleanUpAccount(final ITestResult result) {
        try {
            deletePendingAccount();
        } catch (RuntimeException e) {
            if (result.getThrowable() == null) {
                throw e;
            }
            result.getThrowable().addSuppressed(e);
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        try {
            deletePendingAccount();
        } finally {
            DriverFactory.quitDriver();
        }
    }

    private void deletePendingAccount() {
        if (account != null) {
            account.deleteAccount();
            account = null;
        }
    }
}
