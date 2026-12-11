package Pages;

import Base.BaseTest;
import Classes.Product;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

public class CartPage extends BaseTest {
    public CartPage(){
        PageFactory.initElements(driver,this);
    }

    @FindBy(className = "cart_item")
    public List<WebElement> cartList;

    @FindBy(id = "continue-shopping")
    public WebElement continueShopping;

    @FindBy(id = "checkout")
    public WebElement checkout;

    public void clickOnCheckoutButton(){
        checkout.click();
    }

    public void clickOnContinueShoppingButton(){
        continueShopping.click();
    }

    public void removeItemFromCart(int index){
        cartList.get(index).findElement(By.className("btn_secondary")).click(); //very interesting that the site uses unique IDs for each item's remove button...
    }

    public int getItemId(int index){
        return getProduct(index).getId();
    }

    public Product getProduct(int index){
        return readProduct(cartList.get(index));
    }

    public void clickOnItemUsingText(int index){
        cartList.get(index).findElement(By.className("inventory_item_name")).click();
    }

    //these two functions are made up in the expectation that the user can add/remove quantity of items in the cart. anything using these will be expected to fail

    public void clickOnPlusQuantityButton(int index){
        cartList.get(index).findElement(By.className("inventory_plus_qty")).click();
    }
    public void clickOnMinusQuantityButton(int index){
        cartList.get(index).findElement(By.className("inventory_minus_qty")).click();
    }
}
