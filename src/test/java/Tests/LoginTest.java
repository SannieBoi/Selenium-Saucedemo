package Tests;

import Base.BaseTest;
import Pages.LoginPage;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Random;

public class LoginTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(Method method) {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.navigate().to("https://www.saucedemo.com");

        loginPage = new LoginPage();
        openLogs(method);
    }

    @Test (priority = 1)
    public void standardUserCanLogin() { //i'm going to test whether all users can log in, and then later if everything works.
        String username = validUsernames.get(0);
        report("Logging in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging in");
        report("Logged in, on the inventory page");
    }

    @Test (priority = 2)
    public void problemUserCanLogin() {
        String username = validUsernames.get(2);
        report("Logging in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging in");
        report("Logged in, on the inventory page");
    }

    @Test (priority = 3)
    public void performanceGlitchUserCanLogin() {
        String username = validUsernames.get(3);
        report("Logging in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging in");
        report("Logged in, on the inventory page");
    }

    @Test (priority = 4)
    public void errorUserCanLogin() {
        String username = validUsernames.get(4);
        report("Logging in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging in");
        report("Logged in, on the inventory page");
    }

    @Test (priority = 5)
    public void visualUserCanLogin() {
        String username = validUsernames.get(5);
        report("Logging in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging in");
        report("Logged in, on the inventory page");
    }

    @Test (priority = 6)
    public void lockdownUserCanNOTLogin() {
        String username = validUsernames.get(1);
        report("Trying to log in as " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Sorry, this user has been locked out.";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError, "Error message");
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Login refused with error: " + actualError);
    }

    @DataProvider(name = "invalidUsernames")
    public Object[][] invalidUsernamesProvider(){
        return invalidUsernames.stream().map(u -> new Object[]{u}).toArray(Object[][]::new);
    }

    @Test (priority = 7, dataProvider = "invalidUsernames")
    public void invalidUserCanNOTLogin(String username) {
        report("Trying to log in as invalid user " + username);
        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Username and password do not match any user in this service";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError, "Error message");
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Login refused with error: " + actualError);
    }

    @Test (priority = 8)
    public void userCanNOTLoginWithWrongPassword() {
        String username = validUsernames.get(0);
        report("Trying to log in as " + username + " with a wrong password");
        loginPage.inputUsername(username);
        loginPage.inputPassword("superduperwrongpassw0rd");
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Username and password do not match any user in this service";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError, "Error message");
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Login refused with error: " + actualError);
    }

    @Test (priority = 9)
    public void userCanNOTLoginWithoutUsername() {
        report("Trying to log in with only a password");
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Username is required";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError, "Error message");
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Login refused with error: " + actualError);
    }

    @Test (priority = 10)
    public void userCanNOTLoginWithoutPassword() {
        String username = validUsernames.get(0);
        report("Trying to log in as " + username + " without a password");
        loginPage.inputUsername(username);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Password is required";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError, "Error message");
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed(), "Error dismiss button is not displayed");
        report("Login refused with error: " + actualError);
    }

    @Test (priority = 11)
    public void userCanNOTProceedWithoutLoggingIn() {
        report("Checking that protected pages require login");
        assertProtectedPagesRequireLogin();
        report("All protected pages require login");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }
}
