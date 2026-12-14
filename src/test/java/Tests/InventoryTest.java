package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryTest extends BaseTest {

    private List<Product> validProducts;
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
        inventoryPage = new InventoryPage();
        itemPage = new ItemPage();

        openLogs(method);
        report("Loading the reference product list");
        validProducts = getCorrectProducts();
        report("Loaded " + validProducts.size() + " reference products");

        int usernameIndex = 0;
        login(usernameIndex);
        report(semiDivider);
    }

    @Test(priority = 1)
    public void verifyProductsAreCorrectlyDisplayed() {                 //this test handles users like visual_users where the front page is incorrectly displayed.
        report("Reading products from the inventory page");             //for users like error_user where some items are displayed correctly on the frontpage but not
        List<Product> products = loadProducts();                        //on each product page, ItemTest takes care of those cases.
        report("Found " + products.size() + " products, expected " + validProducts.size());
        Assert.assertEquals(products.size(), validProducts.size(), "Number of products");
        report("Comparing products with the reference list");
        Assert.assertEquals(products, validProducts, "Products on the inventory page");
        report("All products are displayed correctly");
    }

    @Test(priority = 2)
    public void verifySortOptionsSortCorrectly() {
        List<Product> products = validProducts;

        report("Sorting by ZA");
        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.ZA);
        sortProducts(products, InventoryPage.SortOption.ZA);
        Assert.assertEquals(loadProducts(), products, "Product order after sorting by ZA");
        report("Products are in the correct order for ZA");

        report("Sorting by AZ");
        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.AZ);
        sortProducts(products, InventoryPage.SortOption.AZ);
        Assert.assertEquals(loadProducts(), products, "Product order after sorting by AZ");
        report("Products are in the correct order for AZ");

        report("Sorting by LOHI");
        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.LOHI);
        sortProducts(products, InventoryPage.SortOption.LOHI);
        Assert.assertEquals(loadProducts(), products, "Product order after sorting by LOHI");
        report("Products are in the correct order for LOHI");

        report("Sorting by HILO");
        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.HILO);
        sortProducts(products, InventoryPage.SortOption.HILO);
        Assert.assertEquals(loadProducts(), products, "Product order after sorting by HILO");
        report("Products are in the correct order for HILO");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }
}
