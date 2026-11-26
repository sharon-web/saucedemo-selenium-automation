package com.saucedemo.tests;

import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.InventoryPage.SortOption;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductDetailsPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Comparator;
import java.util.List;

import static com.saucedemo.data.TestData.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("SauceDemo")
@Feature("Products Page")
public class ProductsTest extends BaseTest {

    @BeforeMethod
    public void signInAsStandardUser() {
        new LoginPage(driver()).open().loginSuccessfully(STANDARD_USER, PASSWORD);
    }

    /** Page objects are created per call: the test instance is shared by parallel threads, the driver is not. */
    private InventoryPage inventoryPage() {
        return new InventoryPage(driver());
    }

    @Test(description = "All 6 products show a name, description, price and image")
    @Story("Product listing")
    @Severity(SeverityLevel.CRITICAL)
    public void listsAllProductsWithDetails() {
        assertEquals(inventoryPage().title(), "Products");
        assertEquals(inventoryPage().items().size(), PRODUCT_COUNT);
        assertTrue(inventoryPage().allProductsHaveDetails(), "Every product card should be fully populated");
    }

    // ---------- sorting ----------

    @Test(description = "Products are sorted by name A to Z by default")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortsByNameAscendingByDefault() {
        assertEquals(inventoryPage().selectedSortOption(), "az");
        List<String> names = inventoryPage().productNames();
        assertEquals(names, names.stream().sorted().toList());
    }

    @Test(description = "Sort by name Z to A")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortsByNameDescending() {
        inventoryPage().sortBy(SortOption.NAME_Z_TO_A);
        List<String> names = inventoryPage().productNames();
        assertEquals(names, names.stream().sorted(Comparator.reverseOrder()).toList());
    }

    @Test(description = "Sort by price low to high")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortsByPriceAscending() {
        inventoryPage().sortBy(SortOption.PRICE_LOW_TO_HIGH);
        List<Double> prices = inventoryPage().productPrices();
        assertEquals(prices, prices.stream().sorted().toList());
    }

    @Test(description = "Sort by price high to low")
    @Story("Sorting")
    @Severity(SeverityLevel.NORMAL)
    public void sortsByPriceDescending() {
        inventoryPage().sortBy(SortOption.PRICE_HIGH_TO_LOW);
        List<Double> prices = inventoryPage().productPrices();
        assertEquals(prices, prices.stream().sorted(Comparator.reverseOrder()).toList());
    }

    // ---------- cart badge ----------

    @Test(description = "Cart badge updates when products are added and removed")
    @Story("Cart badge")
    @Severity(SeverityLevel.CRITICAL)
    public void cartBadgeTracksAddAndRemove() {
        assertEquals(inventoryPage().cartCount(), 0);

        inventoryPage().addToCart(BACKPACK);
        inventoryPage().waitForCartCount(1);

        inventoryPage().addToCart(BIKE_LIGHT);
        inventoryPage().waitForCartCount(2);

        inventoryPage().removeFromCart(BACKPACK);
        inventoryPage().waitForCartCount(1);

        inventoryPage().removeFromCart(BIKE_LIGHT);
        inventoryPage().waitForCartCount(0);
        assertEquals(inventoryPage().cartCount(), 0);
    }

    // ---------- product details ----------

    @Test(description = "Product details page matches the product listing")
    @Story("Product details")
    @Severity(SeverityLevel.CRITICAL)
    public void productDetailsMatchListing() {
        String listPrice = inventoryPage().priceOf(BACKPACK);

        ProductDetailsPage details = inventoryPage().openProduct(BACKPACK);

        assertEquals(details.name(), BACKPACK);
        assertEquals(details.price(), listPrice);
        assertTrue(details.isDescriptionDisplayed());
        assertTrue(details.isImageDisplayed());
    }

    @Test(description = "Add and remove a product from its details page")
    @Story("Product details")
    @Severity(SeverityLevel.NORMAL)
    public void addAndRemoveFromDetailsPage() {
        ProductDetailsPage details = inventoryPage().openProduct(BACKPACK);

        details.addToCart();
        inventoryPage().waitForCartCount(1);

        details.removeFromCart();
        inventoryPage().waitForCartCount(0);
    }

    @Test(description = "Back to products returns to the full product list")
    @Story("Product details")
    @Severity(SeverityLevel.MINOR)
    public void navigatesBackToProducts() {
        InventoryPage backOnList = inventoryPage().openProduct(BACKPACK).backToProducts();

        assertEquals(backOnList.items().size(), PRODUCT_COUNT);
    }
}
