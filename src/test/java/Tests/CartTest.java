package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CartTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions() {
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
        openLogs();
        int usernameIndex = 0;
        login(usernameIndex);
    }

    @Test(priority = 1)
    public void userCanAddOneItemToCart(){
        int index = 0;

        inventoryPage.addItemToCart(index);
        Product product = inventoryPage.getProduct(index);
        Assert.assertTrue(headerPage.cartNumber.isDisplayed());
        Assert.assertEquals(headerPage.cartNumber.getText(), "1");

        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(productsAreTheSame(product, cartPage.getProduct(0)), "True");  //force 0 here bc it's the first element in the cart always
    }

    @Test(priority = 2)
    public void userCanRemoveItemFromCart(){
        int index = 3;

        inventoryPage.addItemToCart(index);
        headerPage.clickOnShoppingCartButton();

        cartPage.removeItemFromCart(0);
        boolean isNumberPresent = true;
        try{
            Assert.assertFalse(headerPage.cartNumber.isDisplayed());
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e){
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent);
    }

    @Test(priority = 3)
    public void userCanAddMultipleItemsToCart(){
        List<Product> products = new ArrayList<>();

        for(int i = 0; i < 5; i++){
            inventoryPage.addItemToCart(i);
            products.add(inventoryPage.getProduct(i));
            Assert.assertTrue(headerPage.cartNumber.isDisplayed());
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i+1);
        }

        headerPage.clickOnShoppingCartButton();

        Assert.assertEquals(loadCartProducts(), products);
    }

    @Test(priority = 4)
    public void userCanContinueShoppingWhileAddingItemsToCart(){
        List<Product> products = new ArrayList<>();

        for(int i = 0; i < 2; i++){
            inventoryPage.addItemToCart(i);
            products.add(inventoryPage.getProduct(i));
            Assert.assertTrue(headerPage.cartNumber.isDisplayed());
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i+1);
        }
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(loadCartProducts(), products);

        cartPage.clickOnContinueShoppingButton();

        for(int i = 2; i < 5; i++){
            inventoryPage.addItemToCart(i);
            products.add(inventoryPage.getProduct(i));
            Assert.assertTrue(headerPage.cartNumber.isDisplayed());
            Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), i+1);
        }
        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(loadCartProducts(), products);
    }

    @Test(priority = 5)
    public void userCanRemoveItemsFromCartOnInventoryPage(){
        int index = 3;
        inventoryPage.addItemToCart(index);
        Assert.assertTrue(headerPage.cartNumber.isDisplayed());
        Assert.assertEquals(Integer.parseInt(headerPage.cartNumber.getText()), 1);

        inventoryPage.removeItemFromCart(index);
        boolean isNumberPresent = true;
        try{
            Assert.assertFalse(headerPage.cartNumber.isDisplayed());
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e){
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent);
    }

    @Test(priority = 6)
    public void userCanAddItemToCartFromItemPage(){
        int index = 3;
        inventoryPage.clickOnItemUsingText(index);
        itemPage.clickOnAddToCartButton();
        Product product = itemPage.getProduct();
        Assert.assertTrue(headerPage.cartNumber.isDisplayed());
        Assert.assertEquals(headerPage.cartNumber.getText(), "1");

        headerPage.clickOnShoppingCartButton();
        Assert.assertEquals(productsAreTheSame(product, cartPage.getProduct(0)), "True");
    }

    @Test(priority = 7)
    public void userCanRemoveItemFromCartFromItemPage(){
        int index = 3;
        inventoryPage.clickOnItemUsingText(index);
        itemPage.clickOnAddToCartButton();
        Assert.assertTrue(headerPage.cartNumber.isDisplayed());
        Assert.assertEquals(headerPage.cartNumber.getText(), "1");

        itemPage.clickOnRemoveFromCartButton();
        boolean isNumberPresent = true;
        try{
            Assert.assertFalse(headerPage.cartNumber.isDisplayed());
        }
        catch (org.openqa.selenium.NoSuchElementException | StaleElementReferenceException e){
            isNumberPresent = false;
        }
        Assert.assertFalse(isNumberPresent);
    }

    @AfterMethod
    public void tearDown() {
        driver.quit();
        closeLogs();
    }
}
