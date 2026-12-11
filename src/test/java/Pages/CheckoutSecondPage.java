package Pages;

import Base.BaseTest;
import Classes.Product;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CheckoutSecondPage extends BaseTest {
    public CheckoutSecondPage(){
        PageFactory.initElements(driver,this);
    }

    @FindBy(className = "cart_item")
    public List<WebElement> cartList;
    @FindBy(className = "summary_subtotal_label")
    public WebElement subtotal;
    @FindBy(className = "summary_tax_label")
    public WebElement tax;
    @FindBy(className = "summary_total_label")
    public WebElement total;
    @FindBy(id = "finish")
    public WebElement finishButton;
    @FindBy(id = "cancel")
    public WebElement cancelButton;

    private static final Pattern MONEY_PATTERN = Pattern.compile("\\$(\\d+(\\.\\d+)?)");

    public String getItemName(int index){
        return cartList.get(index).findElement(By.className("inventory_item_name")).getText();
    }

    public Product getProduct(int index){
        return readProduct(cartList.get(index));
    }

    private double readAmount(WebElement label){
        Matcher matcher = MONEY_PATTERN.matcher(label.getText());
        if(!matcher.find())
            throw new IllegalStateException("No amount found in: " + label.getText());
        return Double.parseDouble(matcher.group(1));
    }

    public double getSubtotal(){
        return readAmount(subtotal);
    }
    public double getTax(){
        return readAmount(tax);
    }
    public double getTotal(){
        return readAmount(total);
    }

    public void clickFinishButton(){
        finishButton.click();
    }
    public void clickCancelButton(){
        cancelButton.click();
    }
}
