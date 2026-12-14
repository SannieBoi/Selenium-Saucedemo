package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class ItemTest extends BaseTest {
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
        itemPage = new ItemPage();
        cartPage = new CartPage();
        inventoryPage = new InventoryPage();
        openLogs(method);
        int usernameIndex = 0;
        login(usernameIndex);
        report(semiDivider);
    }

    @DataProvider(name = "productIndexes")
    public Object[][] productIndexes(){
        return new Object[][]{{0}, {1}, {2}, {3}, {4}, {5}};
    }

    @Test(priority = 1, dataProvider = "productIndexes")
    public void accessProductPageFromImage(int index) {
        Product expected = inventoryPage.getProduct(index);
        report("Saved product " + (index + 1) + ": " + expected.getName() + " (id " + expected.getId() + ")");
        report("Opening its page by clicking the image");
        inventoryPage.clickOnItemUsingImage(index);
        Product actual = itemPage.getProduct();
        report("Comparing the product page with the saved product");
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
        report("Product page matches");
    }

    @Test(priority = 2, dataProvider = "productIndexes")
    public void accessProductPageFromText(int index) {
        Product expected = inventoryPage.getProduct(index);
        report("Saved product " + (index + 1) + ": " + expected.getName() + " (id " + expected.getId() + ")");
        report("Opening its page by clicking the name");
        inventoryPage.clickOnItemUsingText(index);
        Product actual = itemPage.getProduct();
        report("Comparing the product page with the saved product");
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
        report("Product page matches");
    }

    @Test(priority = 3, dataProvider = "productIndexes")
    public void accessProductPageFromTextFromCart(int index) {
        headerPage = new HeaderPage();
        cartPage = new CartPage();
        Product expected = inventoryPage.getProduct(index);
        report("Saved product " + (index + 1) + ": " + expected.getName() + " (id " + expected.getId() + ")");

        report("Adding it to cart");
        inventoryPage.addItemToCart(index);
        report("Opening shopping cart");
        headerPage.clickOnShoppingCartButton();
        report("Opening its page by clicking the name in the cart");
        cartPage.clickOnItemUsingText(0);
        Product actual = itemPage.getProduct();
        report("Comparing the product page with the saved product");
        Assert.assertEquals(productsAreTheSame(expected, actual), "True");
        report("Product page matches");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }
}
