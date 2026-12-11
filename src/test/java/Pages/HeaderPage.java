package Pages;

import Base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

public class HeaderPage extends BaseTest {
    public HeaderPage() {
        PageFactory.initElements(driver, this);
    }

    @FindBy(id ="react-burger-menu-btn")
    public WebElement burgerMenuButton;

    @FindBy(className = "shopping_cart_link")
    public WebElement shoppingCartButton;

    @FindBy(className = "title") // the "Products" / "Your Cart" heading, not the <title> tag
    public WebElement pageTitle;

    @FindBy(css = ".social a") // the X, Facebook and LinkedIn links in the footer
    public List<WebElement> socialLinks;

    @FindBy(className = "shopping_cart_badge")
    public WebElement cartNumber;

    public void clickOnBurgerMenuButton(){
        burgerMenuButton.click();
    }
    public void clickOnShoppingCartButton(){
        shoppingCartButton.click();
    }
    public void clickOnBurgerMenuItem(String itemName){
        driver.findElement(By.linkText(itemName)).click();
    }
}
