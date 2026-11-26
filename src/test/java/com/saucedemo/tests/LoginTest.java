package com.saucedemo.tests;

import com.saucedemo.config.Config;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.saucedemo.data.TestData.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@Epic("SauceDemo")
@Feature("Sign In")
public class LoginTest extends BaseTest {

    @BeforeMethod
    public void openLoginPage() {
        loginPage().open();
    }

    /** Page objects are created per call: the test instance is shared by parallel threads, the driver is not. */
    private LoginPage loginPage() {
        return new LoginPage(driver());
    }

    @Test(description = "Login form is displayed")
    @Story("Login form")
    @Severity(SeverityLevel.NORMAL)
    public void displaysLoginForm() {
        assertEquals(loginPage().logoText(), "Swag Labs");
        assertTrue(loginPage().isLoginFormDisplayed(), "Username, password and login button should be visible");
        assertEquals(loginPage().passwordFieldType(), "password", "Password should be masked");
    }

    // ---------- standard_user ----------

    @Test(description = "standard_user signs in and lands on the products page")
    @Story("standard_user")
    @Severity(SeverityLevel.BLOCKER)
    public void standardUserCanSignIn() {
        InventoryPage inventoryPage = loginPage().loginSuccessfully(STANDARD_USER, PASSWORD);

        assertTrue(inventoryPage.currentUrl().endsWith("/inventory.html"));
        assertEquals(inventoryPage.title(), "Products");
        assertEquals(inventoryPage.items().size(), PRODUCT_COUNT);
    }

    @Test(description = "standard_user signs out and returns to the login page")
    @Story("standard_user")
    @Severity(SeverityLevel.CRITICAL)
    public void standardUserCanSignOut() {
        LoginPage afterLogout = loginPage().loginSuccessfully(STANDARD_USER, PASSWORD).logout();

        assertTrue(afterLogout.isLoginFormDisplayed());
        assertEquals(afterLogout.currentUrl(), Config.BASE_URL + "/");
    }

    // ---------- locked_out_user ----------

    @Test(description = "locked_out_user is blocked with a locked-out error")
    @Story("locked_out_user")
    @Severity(SeverityLevel.CRITICAL)
    public void lockedOutUserIsBlocked() {
        loginPage().login(LOCKED_OUT_USER, PASSWORD);

        assertEquals(loginPage().errorMessage(), LOCKED_OUT_ERROR);
        assertFalse(loginPage().currentUrl().contains("/inventory.html"), "Locked-out user must not reach products");
    }

    @Test(description = "locked_out_user: both input fields are flagged as invalid")
    @Story("locked_out_user")
    @Severity(SeverityLevel.MINOR)
    public void lockedOutUserInputsAreFlagged() {
        loginPage().login(LOCKED_OUT_USER, PASSWORD);

        assertTrue(loginPage().areInputsMarkedInvalid());
    }

    @Test(description = "locked_out_user can dismiss the error message")
    @Story("locked_out_user")
    @Severity(SeverityLevel.MINOR)
    public void lockedOutErrorCanBeDismissed() {
        loginPage().login(LOCKED_OUT_USER, PASSWORD);
        loginPage().closeError();

        assertFalse(loginPage().isErrorDisplayed(), "Error should be removed after closing it");
    }

    @Test(description = "locked_out_user cannot open the products page directly")
    @Story("locked_out_user")
    @Severity(SeverityLevel.CRITICAL)
    public void lockedOutUserCannotReachProductsDirectly() {
        loginPage().login(LOCKED_OUT_USER, PASSWORD);
        new InventoryPage(driver()).open();

        assertEquals(loginPage().errorMessage(), INVENTORY_ACCESS_ERROR);
    }

    // ---------- negative validation ----------

    @DataProvider(name = "invalidLogins", parallel = true)
    public Object[][] invalidLogins() {
        return new Object[][]{
                {INVALID_USER, INVALID_PASSWORD, INVALID_CREDENTIALS_ERROR},
                {"", PASSWORD, USERNAME_REQUIRED_ERROR},
                {STANDARD_USER, "", PASSWORD_REQUIRED_ERROR},
        };
    }

    @Test(dataProvider = "invalidLogins", description = "Invalid sign-in attempts show the right error")
    @Story("Validation")
    @Severity(SeverityLevel.NORMAL)
    public void invalidLoginShowsError(String username, String password, String expectedError) {
        loginPage().login(username, password);

        assertEquals(loginPage().errorMessage(), expectedError);
    }
}
