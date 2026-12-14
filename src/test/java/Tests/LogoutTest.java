package Tests;

import Base.BaseTest;
import Pages.HeaderPage;
import Pages.LoginPage;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;

public class LogoutTest extends BaseTest {
    @BeforeMethod
    public void setUpPreconditions(Method method) {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.navigate().to("https://www.saucedemo.com");

        loginPage = new LoginPage();
        headerPage = new HeaderPage();
        openLogs(method);
        int usernameIndex = 0;
        login(usernameIndex);
        report(semiDivider);
    }

    @Test(priority = 1)
    public void logoutTest() {
        report("Opening the burger menu");
        headerPage.clickOnBurgerMenuButton();
        report("Clicking Logout");
        headerPage.clickOnBurgerMenuItem("Logout");

        String expectedURL = "https://www.saucedemo.com/";
        String actualURL = driver.getCurrentUrl();
        Assert.assertEquals(actualURL, expectedURL, "URL after logging out");
        report("Back on the login page");

        report("Checking that protected pages now require login");
        assertProtectedPagesRequireLogin();
        report("All protected pages require login");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        driver.quit();
        closeLogs(result);
    }

}
