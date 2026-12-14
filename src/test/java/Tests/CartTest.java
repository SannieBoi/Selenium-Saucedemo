package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CartTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(Method method) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-popup-blocking");
        options.addArguments("test-type");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        driver.manage().deleteAllCookies();
        driver.navigate().to("https://www.saucedemo.com");

        loginPage = new LoginPage();
        headerPage = new HeaderPage();
        cartPage = new CartPage();
        inventoryPage = new InventoryPage();
        itemPage = new ItemPage();
        openLogs(method);
        int usernameIndex = 0;
        login(usernameIndex);
        report(semiDivider);
    }

    @Test(priority = 1)
    public void userCanAddOneItemToCart() {
        int index = 0;

        report("Adding item " + (index + 1) + " to cart");
        inventoryPage.addItemToCart(index);
        Product product = inventoryPage.getProduct(index);
        report("Saved product: " + product.getName() + " (id " + product.getId() + ")");

        report("Checking cart badge");
        Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
        Assert.assertEquals(headerPage.cartNumber.getText(), "1", "Cart badge count");
        report("Cart badge shows 1");

        report("Opening cart and comparing product");
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(productsAreTheSame(product, cartPage.getProduct(0)), "True");  // cart index is always 0 here, it's the only item
        report("Product in cart matches the one added");
    }

    @Test(priority = 2)
    public void userCanRemoveItemFromCart() {
        int index = 3;

        report("Adding item " + (index + 1) + " to cart");
        inventoryPage.addItemToCart(index);
        report("Opening cart");
        headerPage.clickOnShoppingCartButton();

        report("Removing the item from the cart");
        cartPage.removeItemFromCart(0);

        report("Checking that the cart badge is gone");
        boolean isNumberPresent = true;
        try {
            Assert.assertFalse(headerPage.cartNumber.isDisplayed(), "Cart badge is still displayed");
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e) {
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent, "Cart badge is still on the page");
        report("Cart badge is gone");
    }

    @Test(priority = 3)
    public void userCanAddMultipleItemsToCart() {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            report("Adding item " + (i + 1) + " to cart");
            inventoryPage.addItemToCart(i);
            Product product = inventoryPage.getProduct(i);
            products.add(product);
            report("Saved product: " + product.getName() + " (id " + product.getId() + ")");

            Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i + 1, "Cart badge count");
            report("Cart badge shows " + (i + 1));
        }

        report("Opening cart and comparing products");
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(loadCartProducts(), products, "Products in cart");
        report("All " + products.size() + " products in cart match the ones added");
    }

    @Test(priority = 4)
    public void userCanContinueShoppingWhileAddingItemsToCart() {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            report("Adding item " + (i + 1) + " to cart");
            inventoryPage.addItemToCart(i);
            Product product = inventoryPage.getProduct(i);
            products.add(product);
            report("Saved product: " + product.getName() + " (id " + product.getId() + ")");

            Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i + 1, "Cart badge count");
            report("Cart badge shows " + (i + 1));
        }
        report("Opening cart and comparing products");
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(loadCartProducts(), products, "Products in cart (first visit)");
        report("All " + products.size() + " products in cart match the ones added");

        report("Clicking Continue Shopping");
        cartPage.clickOnContinueShoppingButton();

        for (int i = 2; i < 5; i++) {
            report("Adding item " + (i + 1) + " to cart");
            inventoryPage.addItemToCart(i);
            Product product = inventoryPage.getProduct(i);
            products.add(product);
            report("Saved product: " + product.getName() + " (id " + product.getId() + ")");

            Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i + 1, "Cart badge count");
            report("Cart badge shows " + (i + 1));
        }
        report("Opening cart again and comparing products");
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(loadCartProducts(), products, "Products in cart (second visit)");
        report("All " + products.size() + " products in cart match the ones added");
    }

    @Test(priority = 5)
    public void userCanRemoveItemsFromCartOnInventoryPage() {
        int index = 3;

        report("Adding item " + (index + 1) + " to cart");
        inventoryPage.addItemToCart(index);
        Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
        Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), 1, "Cart badge count");
        report("Cart badge shows 1");

        report("Removing item " + (index + 1) + " from cart on the inventory page");
        inventoryPage.removeItemFromCart(index);

        report("Checking that the cart badge is gone");
        boolean isNumberPresent = true;
        try {
            Assert.assertFalse(headerPage.cartNumber.isDisplayed(), "Cart badge is still displayed");
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e) {
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent, "Cart badge is still on the page");
        report("Cart badge is gone");
    }

    @Test(priority = 6)
    public void userCanAddItemToCartFromItemPage() {
        int index = 3;

        report("Opening the page of item " + (index + 1));
        inventoryPage.clickOnItemUsingText(index);
        report("Adding the item to cart");
        itemPage.clickOnAddToCartButton();
        Product product = itemPage.getProduct();
        report("Saved product: " + product.getName() + " (id " + product.getId() + ")");

        Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
        Assert.assertEquals(headerPage.cartNumber.getText(), "1", "Cart badge count");
        report("Cart badge shows 1");

        report("Opening cart and comparing product");
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(productsAreTheSame(product, cartPage.getProduct(0)), "True");
        report("Product in cart matches the one added");
    }

    @Test(priority = 7)
    public void userCanRemoveItemFromCartFromItemPage() {
        int index = 3;

        report("Opening the page of item " + (index + 1));
        inventoryPage.clickOnItemUsingText(index);
        report("Adding the item to cart");
        itemPage.clickOnAddToCartButton();
        Assert.assertTrue(headerPage.cartNumber.isDisplayed(), "Cart badge is not displayed");
        Assert.assertEquals(headerPage.cartNumber.getText(), "1", "Cart badge count");
        report("Cart badge shows 1");

        report("Removing the item from cart on the item page");
        itemPage.clickOnRemoveFromCartButton();

        report("Checking that the cart badge is gone");
        boolean isNumberPresent = true;
        try {
            Assert.assertFalse(headerPage.cartNumber.isDisplayed(), "Cart badge is still displayed");
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e) {
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent, "Cart badge is still on the page");
        report("Cart badge is gone");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }
}
