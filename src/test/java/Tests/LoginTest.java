package Tests;

import Base.BaseTest;
import Pages.LoginPage;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.Random;

public class LoginTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(){
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.navigate().to("https://www.saucedemo.com");

        loginPage = new LoginPage();
        openLogs();
    }

    @Test (priority = 1)
    public void standardUserCanLogin() { //i'm going to test whether all users can log in, and then later if everything works.
        loginPage.inputUsername(validUsernames.get(0));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
    }

    @Test (priority = 2)
    public void problemUserCanLogin() {
        loginPage.inputUsername(validUsernames.get(2));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
    }

    @Test (priority = 3)
    public void performanceGlitchUserCanLogin() {
        loginPage.inputUsername(validUsernames.get(3));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
    }

    @Test (priority = 4)
    public void errorUserCanLogin() {
        loginPage.inputUsername(validUsernames.get(4));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
    }

    @Test (priority = 5)
    public void visualUserCanLogin() {
        loginPage.inputUsername(validUsernames.get(5));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedURL = "https://www.saucedemo.com/inventory.html";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
    }

    @Test (priority = 6)
    public void lockdownUserCanNOTLogin(){
        loginPage.inputUsername(validUsernames.get(1));
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Sorry, this user has been locked out.";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError);
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed());
    }

    @DataProvider(name = "invalidUsernames")
    public Object[][] invalidUsernamesProvider(){
        return invalidUsernames.stream().map(u -> new Object[]{u}).toArray(Object[][]::new);
    }

    @Test (priority = 7, dataProvider = "invalidUsernames")
    public void invalidUserCanNOTLogin(String username){

        loginPage.inputUsername(username);
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Username and password do not match any user in this service";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError);
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed());
    }

    @Test (priority = 8)
    public void userCanNOTLoginWithWrongPassword(){
        loginPage.inputUsername(validUsernames.get(0));
        loginPage.inputPassword("superduperwrongpassw0rd");
        loginPage.clickOnLoginButton();

        String expectedError = "Epic sadface: Username and password do not match any user in this service";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError);
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed());
    }

    @Test (priority = 9)
    public void userCanNOTLoginWithoutUsername(){
        loginPage.inputPassword(validPassword);
        loginPage.clickOnLoginButton();
        String expectedError = "Epic sadface: Username is required";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError);
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed());
    }

    @Test (priority = 10)
    public void userCanNOTLoginWithoutPassword(){
        loginPage.inputUsername(validUsernames.get(0));
        loginPage.clickOnLoginButton();
        String expectedError = "Epic sadface: Password is required";
        String actualError = loginPage.errorContainer.getText();
        Assert.assertEquals(actualError, expectedError);
        Assert.assertTrue(loginPage.errorDismissButton.isDisplayed());
    }

    @Test (priority = 11)
    public void userCanNOTProceedWithoutLoggingIn(){
        assertProtectedPagesRequireLogin();
    }

    @AfterMethod
    public void tearDown(){
        driver.quit();
        closeLogs();
    }
}
