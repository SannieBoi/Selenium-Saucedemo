package Tests;

import Base.BaseTest;
import Pages.HeaderPage;
import Pages.LoginPage;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class LogoutTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(){
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.navigate().to("https://www.saucedemo.com");

        loginPage = new LoginPage();
        headerPage = new HeaderPage();
        openLogs();
        int usernameIndex = 0;
        login(usernameIndex);
    }

    @Test(priority = 1)
    public void logoutTest(){
        headerPage.clickOnBurgerMenuButton();
        headerPage.clickOnBurgerMenuItem("Logout");

        String expectedURL = "https://www.saucedemo.com/";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL);
        assertProtectedPagesRequireLogin();
    }

    @AfterMethod
    public void tearDown(){
        driver.quit();
        closeLogs();
    }

}
