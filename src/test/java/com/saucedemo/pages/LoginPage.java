package com.saucedemo.pages;

import com.saucedemo.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By LOGO = By.className("login_logo");
    private static final By USERNAME = dataTest("username");
    private static final By PASSWORD = dataTest("password");
    private static final By LOGIN_BUTTON = dataTest("login-button");
    private static final By ERROR = dataTest("error");
    private static final By ERROR_CLOSE_BUTTON = dataTest("error-button");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the login page")
    public LoginPage open() {
        driver.get(Config.BASE_URL);
        visible(LOGIN_BUTTON);
        return this;
    }

    @Step("Sign in as '{username}'")
    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    @Step("Sign in as '{username}' and expect the products page")
    public InventoryPage loginSuccessfully(String username, String password) {
        login(username, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    @Step("Close the error message")
    public void closeError() {
        click(ERROR_CLOSE_BUTTON);
    }

    public String logoText() {
        return text(LOGO);
    }

    public boolean isLoginFormDisplayed() {
        return visible(USERNAME).isDisplayed()
                && visible(PASSWORD).isDisplayed()
                && visible(LOGIN_BUTTON).isDisplayed();
    }

    public String passwordFieldType() {
        return visible(PASSWORD).getAttribute("type");
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean isErrorDisplayed() {
        return isPresent(ERROR);
    }

    public boolean areInputsMarkedInvalid() {
        return visible(USERNAME).getAttribute("class").contains("input_error")
                && visible(PASSWORD).getAttribute("class").contains("input_error");
    }
}
