package Tests;

import Base.BaseTest;
import Classes.Product;
import Pages.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryTest extends BaseTest {

    private List<Product> validProducts;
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
        inventoryPage = new InventoryPage();
        itemPage = new ItemPage();

        validProducts = getCorrectProducts();

        openLogs();
        int usernameIndex = 0;
        login(usernameIndex);
    }

    @Test(priority = 1)
    public void verifyProductsAreCorrectlyDisplayed(){                  //this test handles users like visual_users where the front page is incorrectly displayed.
        List<Product> products = loadProducts();                        //for users like error_user where some items are displayed correctly on the frontpage but not
        Assert.assertEquals(products.size(), validProducts.size());     //on each product page, ItemTest takes care of those cases.
        Assert.assertEquals(products, validProducts);
    }

    @Test(priority = 2)
    public void verifySortOptionsSortCorrectly(){
        List<Product> products = validProducts;

        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.ZA);
        sortProducts(products, InventoryPage.SortOption.ZA);
        Assert.assertEquals(loadProducts(), products);

        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.AZ);
        sortProducts(products, InventoryPage.SortOption.AZ);
        Assert.assertEquals(loadProducts(), products);

        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.LOHI);
        sortProducts(products, InventoryPage.SortOption.LOHI);
        Assert.assertEquals(loadProducts(), products);

        inventoryPage.clickOnSortButton();
        inventoryPage.chooseSortOption(InventoryPage.SortOption.HILO);
        sortProducts(products, InventoryPage.SortOption.HILO);
        Assert.assertEquals(loadProducts(), products);
    }

    @AfterMethod
    public void tearDown() {
        driver.quit();
        closeLogs();
    }
}
