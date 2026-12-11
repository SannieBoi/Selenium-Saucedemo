package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class ItemTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(){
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
        itemPage = new ItemPage();
        cartPage = new CartPage();
        inventoryPage = new InventoryPage();
        openLogs();
        int usernameIndex = 0;
        login(usernameIndex);
    }

    @DataProvider(name = "productIndexes")
    public Object[][] productIndexes(){
        return new Object[][]{{0}, {1}, {2}, {3}, {4}, {5}};
    }

    @Test(priority = 1, dataProvider = "productIndexes")
    public void accessProductPageFromImage(int index){
        Product expected = inventoryPage.getProduct(index);
        inventoryPage.clickOnItemUsingImage(index);
        Product actual = itemPage.getProduct();
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
    }

    @Test(priority = 2, dataProvider = "productIndexes")
    public void accessProductPageFromText(int index){
        Product expected = inventoryPage.getProduct(index);
        inventoryPage.clickOnItemUsingText(index);
        Product actual = itemPage.getProduct();
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
    }

    @Test(priority = 3, dataProvider = "productIndexes")
    public void accessProductPageFromTextFromCart(int index){
        headerPage = new HeaderPage();
        cartPage = new CartPage();
        Product expected = inventoryPage.getProduct(index);

        inventoryPage.addItemToCart(index);
        headerPage.clickOnShoppingCartButton();
        cartPage.clickOnItemUsingText(0);
        Product actual = itemPage.getProduct();
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
    }

    @AfterMethod
    public void tearDown(){
        driver.quit();
        closeLogs();
    }
}
