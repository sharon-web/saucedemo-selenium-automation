package com.saucedemo.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductDetailsPage extends BasePage {

    private static final By NAME = dataTest("inventory-item-name");
    private static final By DESCRIPTION = dataTest("inventory-item-desc");
    private static final By PRICE = dataTest("inventory-item-price");
    private static final By IMAGE = By.className("inventory_details_img");
    private static final By ADD_TO_CART_BUTTON = dataTest("add-to-cart");
    private static final By REMOVE_BUTTON = dataTest("remove");
    private static final By BACK_BUTTON = dataTest("back-to-products");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailsPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/inventory-item.html?id="));
        visible(NAME);
        return this;
    }

    public String name() {
        return text(NAME);
    }

    public String price() {
        return text(PRICE);
    }

    public boolean isDescriptionDisplayed() {
        return visible(DESCRIPTION).isDisplayed();
    }

    public boolean isImageDisplayed() {
        return visible(IMAGE).isDisplayed();
    }

    @Step("Add the product to the cart")
    public void addToCart() {
        click(ADD_TO_CART_BUTTON);
        visible(REMOVE_BUTTON);
    }

    @Step("Remove the product from the cart")
    public void removeFromCart() {
        click(REMOVE_BUTTON);
        visible(ADD_TO_CART_BUTTON);
    }

    @Step("Go back to the products page")
    public InventoryPage backToProducts() {
        click(BACK_BUTTON);
        return new InventoryPage(driver).waitUntilLoaded();
    }
}
