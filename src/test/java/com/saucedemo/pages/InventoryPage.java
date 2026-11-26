package com.saucedemo.pages;

import com.saucedemo.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class InventoryPage extends BasePage {

    private static final By TITLE = dataTest("title");
    private static final By ITEMS = dataTest("inventory-item");
    private static final By ITEM_NAME = dataTest("inventory-item-name");
    private static final By ITEM_DESCRIPTION = dataTest("inventory-item-desc");
    private static final By ITEM_PRICE = dataTest("inventory-item-price");
    private static final By ITEM_IMAGE = By.cssSelector("img.inventory_item_img");
    private static final By SORT_DROPDOWN = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = dataTest("logout-sidebar-link");

    /** Sort options as they appear in the dropdown's value attribute. */
    public enum SortOption {
        NAME_A_TO_Z("az"), NAME_Z_TO_A("za"), PRICE_LOW_TO_HIGH("lohi"), PRICE_HIGH_TO_LOW("hilo");

        private final String value;

        SortOption(String value) {
            this.value = value;
        }
    }

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the products page directly")
    public InventoryPage open() {
        driver.get(Config.BASE_URL + "/inventory.html");
        return this;
    }

    public InventoryPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/inventory.html"));
        visible(TITLE);
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    public List<WebElement> items() {
        return all(ITEMS);
    }

    public List<String> productNames() {
        return all(ITEM_NAME).stream().map(WebElement::getText).toList();
    }

    public List<Double> productPrices() {
        return all(ITEM_PRICE).stream()
                .map(price -> Double.parseDouble(price.getText().replace("$", "")))
                .toList();
    }

    public String priceOf(String productName) {
        return item(productName).findElement(ITEM_PRICE).getText();
    }

    /** True when every product card shows a name, description, formatted price and image. */
    public boolean allProductsHaveDetails() {
        return items().stream().allMatch(item ->
                !item.findElement(ITEM_NAME).getText().isBlank()
                        && !item.findElement(ITEM_DESCRIPTION).getText().isBlank()
                        && item.findElement(ITEM_PRICE).getText().matches("^\\$\\d+\\.\\d{2}$")
                        && item.findElement(ITEM_IMAGE).isDisplayed()
                        && !item.findElement(ITEM_IMAGE).getAttribute("src").isBlank());
    }

    public String selectedSortOption() {
        return new Select(visible(SORT_DROPDOWN)).getFirstSelectedOption().getAttribute("value");
    }

    @Step("Sort products by {option}")
    public void sortBy(SortOption option) {
        new Select(visible(SORT_DROPDOWN)).selectByValue(option.value);
    }

    @Step("Add '{productName}' to the cart")
    public void addToCart(String productName) {
        click(cartButton(productName, "add-to-cart"));
    }

    @Step("Remove '{productName}' from the cart")
    public void removeFromCart(String productName) {
        click(cartButton(productName, "remove"));
    }

    @Step("Open the details page for '{productName}'")
    public ProductDetailsPage openProduct(String productName) {
        click(By.xpath("//*[@data-test='inventory-item-name' and text()='" + productName + "']"));
        return new ProductDetailsPage(driver).waitUntilLoaded();
    }

    @Step("Sign out")
    public LoginPage logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);
        return new LoginPage(driver);
    }

    /** Badge count, or 0 when the badge is hidden (empty cart). */
    public int cartCount() {
        List<WebElement> badge = driver.findElements(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    public void waitForCartCount(int expected) {
        if (expected == 0) {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(CART_BADGE));
        } else {
            wait.until(ExpectedConditions.textToBe(CART_BADGE, String.valueOf(expected)));
        }
    }

    private WebElement item(String productName) {
        return items().stream()
                .filter(item -> item.findElement(ITEM_NAME).getText().equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productName));
    }

    private By cartButton(String productName, String action) {
        String slug = productName.toLowerCase().replace(' ', '-');
        return dataTest(action + "-" + slug);
    }
}
