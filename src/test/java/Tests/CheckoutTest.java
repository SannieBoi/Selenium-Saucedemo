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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CheckoutTest extends BaseTest {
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
        checkoutFirstPage = new CheckoutFirstPage();
        checkoutSecondPage = new CheckoutSecondPage();
        checkoutThirdPage = new CheckoutThirdPage();
        openLogs(method);
        int usernameIndex = 0;
        login(usernameIndex);
        report(semiDivider);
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
        report("Expected subtotal $" + itemTotal + ", tax $" + tax + ", total $" + total);
        Assert.assertEquals(checkoutSecondPage.getSubtotal(), itemTotal.doubleValue(), 0.001, "Item subtotal");
        Assert.assertEquals(checkoutSecondPage.getTax(), tax.doubleValue(), 0.001, "Tax");
        Assert.assertEquals(checkoutSecondPage.getTotal(), total.doubleValue(), 0.001, "Total");
    }

    @Test(priority = 1, dataProvider = "checkoutValidValuesProvider")
    public void testCheckout(String firstName, String lastName, String zipCode) {
        int index = 3;
        report("Checkout data: " + firstName + " / " + lastName + " / " + zipCode);

        Product expected = inventoryPage.getProduct(index);
        report("Adding item " + (index + 1) + " to cart: " + expected.getName());
        inventoryPage.addItemToCart(index);
        report("Opening shopping cart");
        headerPage.clickOnShoppingCartButton();
        report("Going to checkout");
        cartPage.clickOnCheckoutButton();

        report("Entering first name, last name and zip code");
        checkoutFirstPage.inputFirstName(firstName);
        checkoutFirstPage.inputLastName(lastName);
        checkoutFirstPage.inputPostalCode(zipCode);
        report("Continuing to step two");
        checkoutFirstPage.clickContinueButton();

        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-step-two.html", "URL after step one");
        report("On step two, comparing product");
        Assert.assertEquals(productsAreTheSame(expected, checkoutSecondPage.getProduct(0)), "True");
        report("Product matches, checking prices");
        assertPrice(expected);
        report("Subtotal, tax and total are correct");

        report("Clicking Finish");
        checkoutSecondPage.clickFinishButton();
        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-complete.html", "URL after finishing");
        Assert.assertEquals(headerPage.pageTitle.getText(), "Checkout: Complete!", "Page title");
        Assert.assertEquals(checkoutThirdPage.completeText.getText(), checkoutThirdPage.expectedCompleteText, "Completion text");
        report("Checkout complete");
    }

    @Test(priority = 2)
    public void userCanNOTProceedWithoutEnteringData() {
        int index = 3;

        Product expected = inventoryPage.getProduct(index);
        report("Adding item " + (index + 1) + " to cart: " + expected.getName());
        inventoryPage.addItemToCart(index);
        report("Opening shopping cart");
        headerPage.clickOnShoppingCartButton();
        report("Going to checkout");
        cartPage.clickOnCheckoutButton();

        report("Clicking Continue with all fields empty");
        checkoutFirstPage.clickContinueButton();
        Assert.assertEquals(checkoutFirstPage.errorMessage.getText(), "Error: First Name is required", "Error message");
        report("Error shown: First Name is required");
    }

    @Test(priority = 3, dataProvider = "checkoutInvalidValuesProvider")
    public void userCanNOTProceedWithoutEnteringValidData(String firstName, String lastName, String zipCode) {
        int index = 3;
        report("Checkout data: " + firstName + " / " + lastName + " / " + zipCode);

        Product expected = inventoryPage.getProduct(index);
        report("Adding item " + (index + 1) + " to cart: " + expected.getName());
        inventoryPage.addItemToCart(index);
        report("Opening shopping cart");
        headerPage.clickOnShoppingCartButton();
        report("Going to checkout");
        cartPage.clickOnCheckoutButton();

        report("Entering invalid first name, last name or zip code");
        checkoutFirstPage.inputFirstName(firstName);
        checkoutFirstPage.inputLastName(lastName);
        checkoutFirstPage.inputPostalCode(zipCode);
        report("Trying to continue to step two");
        checkoutFirstPage.clickContinueButton();

        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/checkout-step-one.html", "Should stay on step one"); //we want fails here since the page doesn't check these values at all - bug
        Assert.assertTrue(checkoutFirstPage.errorMessage.isDisplayed(), "Error message is not displayed");
        Assert.assertTrue(checkoutFirstPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Stayed on step one and an error is shown");
    }

    @Test(priority = 4)
    public void userCanNOTCheckoutWithEmptyCart() {
        report("Opening the empty shopping cart");
        headerPage.clickOnShoppingCartButton();
        report("Checking that the Checkout button is not available");
        Assert.assertFalse(cartPage.checkout.isDisplayed(), "Checkout button is displayed with an empty cart"); //once again expecting to fail here since the site does not prevent you from checking out with an empty cart
        report("Checkout button is not available");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }
}
