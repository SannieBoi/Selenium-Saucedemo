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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CheckoutTest extends BaseTest {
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
        headerPage = new HeaderPage();
        cartPage = new CartPage();
        inventoryPage = new InventoryPage();
        checkoutFirstPage = new CheckoutFirstPage();
        checkoutSecondPage = new CheckoutSecondPage();
        checkoutThirdPage = new CheckoutThirdPage();
        openLogs();
        int usernameIndex = 0;
        login(usernameIndex);
    }

    public Object[][] attemptPassingData(boolean validFirstName, boolean validLastName, boolean validZipCode){
        List<String> firstNames = validFirstName ? validFirstNames : invalidFirstNames;
        List<String> lastNames  = validLastName  ? validLastNames  : invalidLastNames;
        List<String> zipCodes   = validZipCode   ? validZipCodes   : invalidZipCodes;

        int rows = Math.min(firstNames.size(), Math.min(lastNames.size(), zipCodes.size()));
        Object[][] data = new Object[rows][3];
        for(int i = 0; i < rows; i++){
            data[i][0] = firstNames.get(i);
            data[i][1] = lastNames.get(i);
            data[i][2] = zipCodes.get(i);
        }
        return data;
    }

    @DataProvider (name = "checkoutValidValuesProvider")
    public Object[][] checkoutValidValuesProvider(){
        return attemptPassingData(true, true, true);
    }

    @DataProvider (name = "checkoutInvalidValuesProvider")
    public Object[][] checkoutInvalidValuesProvider(){
        List<Object[]> data = new ArrayList<>();
        data.addAll(Arrays.asList(attemptPassingData(false, true, true)));
        data.addAll(Arrays.asList(attemptPassingData(true, false, true)));
        data.addAll(Arrays.asList(attemptPassingData(true, true, false)));
        return data.toArray(new Object[0][]);
    }

    public void assertPrice(Product expected){
        BigDecimal itemTotal = parsePrice(expected.getPrice());
        BigDecimal tax = itemTotal.multiply(new BigDecimal("0.08")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = itemTotal.add(tax);
        Assert.assertEquals(checkoutSecondPage.getSubtotal(), itemTotal.doubleValue(), 0.001);
        Assert.assertEquals(checkoutSecondPage.getTax(), tax.doubleValue(), 0.001);
        Assert.assertEquals(checkoutSecondPage.getTotal(), total.doubleValue(), 0.001);
    }

    @Test(priority = 1, dataProvider = "checkoutValidValuesProvider")
    public void testCheckout(String firstName, String lastName, String zipCode){
        int index = 3;
        Product expected = inventoryPage.getProduct(index);
        inventoryPage.addItemToCart(index);             report("Added item " + (index+1) + " to cart: " + expected.getName());
        headerPage.clickOnShoppingCartButton();         report("Opening shoipping cart...");
        cartPage.clickOnCheckoutButton();               report("Going to checkout with: " + expected.getName());

        checkoutFirstPage.inputFirstName(firstName);    report("\nInputting values...");
        checkoutFirstPage.inputLastName(lastName);
        checkoutFirstPage.inputPostalCode(zipCode);
        checkoutFirstPage.clickContinueButton();        report("Continuing to step two...");

        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-step-two.html");
        Assert.assertEquals(productsAreTheSame(expected, checkoutSecondPage.getProduct(0)), "True");         report("On step two.");
        assertPrice(expected);                                                                                              report("Checking total...");

        checkoutSecondPage.clickFinishButton();                                                                             report("\nContinuing...");
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-complete.html");
        Assert.assertEquals(headerPage.pageTitle.getText(), "Checkout: Complete!");
        Assert.assertEquals(checkoutThirdPage.completeText.getText(), checkoutThirdPage.expectedCompleteText);              report("Checkout complete.");
    }

    @Test(priority = 2)
    public void userCanNOTProceedWithoutEnteringData(){
        int index = 3;
        Product expected = inventoryPage.getProduct(index);
        inventoryPage.addItemToCart(index);             report("Added item " + (index+1) + " to cart: " + expected.getName());
        headerPage.clickOnShoppingCartButton();         report("Opening shoipping cart...");
        cartPage.clickOnCheckoutButton();               report("Going to checkout with: " + expected.getName());

        checkoutFirstPage.clickContinueButton();        report("Continuing to step two...");
        Assert.assertEquals(checkoutFirstPage.errorMessage.getText(), "Error: First Name is required");
    }

    @Test(priority = 3, dataProvider = "checkoutInvalidValuesProvider")
    public void userCanNOTProceedWithoutEnteringValidData(String firstName, String lastName, String zipCode){
        int index = 3;
        Product expected = inventoryPage.getProduct(index);
        inventoryPage.addItemToCart(index);             report("Added item " + (index+1) + " to cart: " + expected.getName());
        headerPage.clickOnShoppingCartButton();         report("Opening shoipping cart...");
        cartPage.clickOnCheckoutButton();               report("Going to checkout with: " + expected.getName());

        checkoutFirstPage.inputFirstName(firstName);    report("\nInputting invalid values...");
        checkoutFirstPage.inputLastName(lastName);
        checkoutFirstPage.inputPostalCode(zipCode);
        checkoutFirstPage.clickContinueButton();        report("Trying to continue to step two...");

        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-step-one.html"); //we want fails here since the page doesn't check these values at all - bug
        Assert.assertTrue(checkoutFirstPage.errorMessage.isDisplayed());
        Assert.assertTrue(checkoutFirstPage.errorDismissButton.isDisplayed());      report("Failed successfully.");
    }

    @Test(priority = 4)
    public void userCanNOTCheckoutWithEmptyCart(){
        headerPage.clickOnShoppingCartButton();
        Assert.assertFalse(cartPage.checkout.isDisplayed()); //once again expecting to fail here since the site does not prevent you from checking out with an empty cart
    }

    @AfterMethod
    public void tearDown(){
        driver.quit();
        closeLogs();
    }
}
