package Base;

import Classes.Product;
import Pages.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.*;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BaseTest {
    public static WebDriver driver;
    public ExcelReader excelReader;

    public List<String> validUsernames = new ArrayList<>();
    public List<String> invalidUsernames = new ArrayList<>();
    public String validPassword;
    public List<String> invalidPasswords = new ArrayList<>();
    public List<String> siteLinks = new ArrayList<>();
    public List<String> validFirstNames = new ArrayList<>();
    public List<String> invalidFirstNames = new ArrayList<>();
    public List<String> validLastNames = new ArrayList<>();
    public List<String> invalidLastNames = new ArrayList<>();
    public List<String> validZipCodes = new ArrayList<>();
    public List<String> invalidZipCodes = new ArrayList<>();

    public LoginPage loginPage;
    public InventoryPage inventoryPage;
    public HeaderPage headerPage;
    public CartPage cartPage;
    public CheckoutFirstPage checkoutFirstPage;
    public CheckoutSecondPage checkoutSecondPage;
    public CheckoutThirdPage checkoutThirdPage;
    public ItemPage itemPage;

    public final String logDivider = "::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::";
    public final String semiDivider = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -";

    @BeforeClass
    public void setUp() throws IOException {
        WebDriverManager.chromedriver().setup();
        excelReader = new ExcelReader("src/test/java/TestData.xlsx");
        loadValues();
    }

    public void openLogs(Method method){
        report("\n" + logDivider);
        report("Test: " + method.getName());
        report(semiDivider);
    }

    public void closeLogs(ITestResult result){
        report(semiDivider);
        switch (result.getStatus()) {
            case ITestResult.SUCCESS -> report("Result: PASSED");
            case ITestResult.FAILURE -> report("Result: FAILED - " + result.getThrowable().getMessage());
            default                  -> report("Result: SKIPPED");
        }
        report(logDivider + "\n");
    }

    public void scrollToElement(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        Thread.sleep(1000);
    }

    public void login(int index){
        loginPage.inputUsername(validUsernames.get(index));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();
        Reporter.log("Logged in as " + validUsernames.get(index), true);
    }

    public void logout(){
        headerPage.clickOnBurgerMenuButton();
        headerPage.clickOnBurgerMenuItem("Logout");
    }

    public void assertProtectedPagesRequireLogin(){
        for(int i = 1; i < siteLinks.size(); i++){
            report("Opening " + siteLinks.get(i) + " without being logged in");
            driver.navigate().to(siteLinks.get(i));
            String expectedErrorPart1 = "Epic sadface: You can only access";
            String expectedErrorPart2 = "when you are logged in.";
            String actualError = loginPage.errorContainer.getText();
            Assert.assertTrue(actualError.contains(expectedErrorPart1), "Unexpected error message: " + actualError);
            Assert.assertTrue(actualError.contains(expectedErrorPart2), "Unexpected error message: " + actualError);
            Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
            report("Redirected to login with an error");
        }
    }

    public void loadValues(){
        for(int i = 1; i <= excelReader.getLastRow("Usernames"); i++){
            String validUsername = excelReader.getStringData("Usernames", i, 0);
            String invalidUsername = excelReader.getStringData("Usernames", i, 1);
            if (!validUsername.isEmpty()) validUsernames.add(validUsername);
            if (!invalidUsername.isEmpty()) invalidUsernames.add(invalidUsername);
        }
        validPassword = excelReader.getStringData("Passwords", 1, 0);
        for(int i = 1; i <= excelReader.getLastRow("Passwords"); i++){
            String invalidPassword = excelReader.getStringData("Passwords", i, 1);
            if (!invalidPassword.isEmpty()) invalidPasswords.add(invalidPassword);
        }
        for(int i = 0; i <= excelReader.getLastRow("Site links"); i++){
            String siteLink = excelReader.getStringData("Site links", i, 0);
            if (!siteLink.isEmpty()) siteLinks.add(siteLink);
        }

        for(int i = 1; i <= excelReader.getLastRow("Checkout"); i++){
            String validFirstName = excelReader.getStringData("Checkout", i, 0);
            String validLastName = excelReader.getStringData("Checkout", i, 1);
            String validZipCode = excelReader.getStringData("Checkout", i, 2);
            String invalidFirstName = excelReader.getStringData("Checkout", i, 3);
            String invalidLastName = excelReader.getStringData("Checkout", i, 4);
            String invalidZipCode = excelReader.getStringData("Checkout", i, 5);

            if (!validFirstName.isEmpty()) validFirstNames.add(validFirstName);
            if (!validLastName.isEmpty()) validLastNames.add(validLastName);
            if (!validZipCode.isEmpty()) validZipCodes.add(validZipCode);
            if (!invalidFirstName.isEmpty()) invalidFirstNames.add(invalidFirstName);
            if (!invalidLastName.isEmpty()) invalidLastNames.add(invalidLastName);
            if (!invalidZipCode.isEmpty()) invalidZipCodes.add(invalidZipCode);
        }
    }

    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("item_(\\d+)_title_link");

    public int extractProductId(String titleLinkId){
        Matcher matcher = PRODUCT_ID_PATTERN.matcher(titleLinkId);
        if(!matcher.find())
            throw new IllegalArgumentException();
        return Integer.parseInt(matcher.group(1));
    }

    public Product readProduct(WebElement item){
        String name  = item.findElement(By.className("inventory_item_name")).getText();
        String desc  = item.findElement(By.className("inventory_item_desc")).getText();
        String price = item.findElement(By.className("inventory_item_price")).getText();
        String titleLinkId = item.findElement(By.cssSelector("a[id$='_title_link']")).getAttribute("id");
        return new Product(name, desc, price, null, extractProductId(titleLinkId));
    }

    public List<Product> loadProducts(){
        List<Product> products = new ArrayList<>();
        for(int i = 0; i < inventoryPage.inventoryList.size(); i++){
            products.add(inventoryPage.getProduct(i));
        }
        return products;
    }

    public List<Product> loadCartProducts(){
        List<Product> products = new ArrayList<>();
        for(int i = 0; i < cartPage.cartList.size(); i++){
            products.add(cartPage.getProduct(i));
        }
        return products;
    }

    public String productsAreTheSame(Product expected, Product actual){
        List<String> mismatches = new ArrayList<>();

        if(expected.getId() != actual.getId())
            mismatches.add(mismatch("IDs", expected.getId(), actual.getId()));
        if(!Objects.equals(expected.getName(), actual.getName()))
            mismatches.add(mismatch("Names", expected.getName(), actual.getName()));
        if(!Objects.equals(expected.getDescription(), actual.getDescription()))
            mismatches.add(mismatch("Descriptions", expected.getDescription(), actual.getDescription()));
        if(!Objects.equals(expected.getPrice(), actual.getPrice()))
            mismatches.add(mismatch("Prices", expected.getPrice(), actual.getPrice()));
        if(hasImage(expected) && hasImage(actual) && !expected.getImg().equals(actual.getImg()))
            mismatches.add(mismatch("Images", expected.getImg(), actual.getImg()));

        return mismatches.isEmpty() ? "True" : String.join("\n", mismatches);
    }

    public BigDecimal parsePrice(String price){
        return new BigDecimal(price.replace("$", "").trim());
    }

    private String mismatch(String field, Object expected, Object actual){
        return field + " do not match. Expected: " + expected + " | Actual: " + actual;
    }

    private boolean hasImage(Product product){
        return product.getImg() != null && !product.getImg().isEmpty();
    }

    public void report(String string){
        Reporter.log(string, true);
    }

    public List<Product> getCorrectProducts(){              //this function basically just replaces having a backend to check against.
        int index = 0;                                      //since saucedemo does not provide documentation or any such valid source except for standard_user,
        loginPage.inputUsername(validUsernames.get(index)); //this function is a stand-in for loading values from an SQL table or asking devs for example.
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();
        List<Product> products = loadProducts();
        logout();
        return products;
    }

    public void sortProducts(List<Product> products, InventoryPage.SortOption sortOption) {
        switch (sortOption) {
            case AZ:
                products.sort(Comparator.comparing(Product::getName));
                break;
            case ZA:
                products.sort(Comparator.comparing(Product::getName).reversed());
                break;
            case LOHI:
                products.sort(Comparator.comparing(p -> parsePrice(p.getPrice())));
                break;
            case HILO:
                products.sort(Comparator.comparing((Product p) -> parsePrice(p.getPrice())).reversed());
                break;
            default:
                throw new IllegalArgumentException("Invalid sort option");
        }
    }
}
