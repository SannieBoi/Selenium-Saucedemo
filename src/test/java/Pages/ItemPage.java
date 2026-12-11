package Pages;

import Base.BaseTest;
import Classes.Product;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ItemPage extends BaseTest {
    public ItemPage() {
        PageFactory.initElements(driver, this);
    }

    @FindBy(className = "inventory_details_name")
    public WebElement itemName;

    @FindBy(className = "inventory_details_desc")
    public WebElement itemDescription;

    @FindBy(className = "inventory_details_price")
    public WebElement itemPrice;

    @FindBy(className = "inventory_details_img")
    public WebElement itemImage;

    @FindBy(id = "add-to-cart")
    public WebElement addToCartButton;

    @FindBy(id = "remove")
    public WebElement removeFromCartButton;

    private static final Pattern URL_ID_PATTERN = Pattern.compile("[?&]id=(\\d+)");

    public int getItemId(){
        Matcher matcher = URL_ID_PATTERN.matcher(driver.getCurrentUrl());
        if(!matcher.find())
            throw new IllegalStateException("No product id in URL: " + driver.getCurrentUrl());
        return Integer.parseInt(matcher.group(1));
    }

    public Product getProduct(){
        return new Product(itemName.getText(), itemDescription.getText(), itemPrice.getText(),
                itemImage.getAttribute("src"), getItemId());
    }

    public void clickOnAddToCartButton(){
        addToCartButton.click();
    }
    public void clickOnRemoveFromCartButton(){
        removeFromCartButton.click();
    }
}
