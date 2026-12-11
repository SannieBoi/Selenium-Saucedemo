package Pages;

import Base.BaseTest;
import Classes.Product;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class InventoryPage extends BaseTest {
    public InventoryPage(){
        PageFactory.initElements(driver, this);
    }

    @FindBy(className = "inventory_item")
    public List<WebElement> inventoryList;

    @FindBy(className = "product_sort_container")
    public WebElement sortButton;

    public enum SortOption{
        AZ, ZA, LOHI, HILO;
    }

    public void chooseSortOption(SortOption sortOption){
        Select options = new Select(sortButton);
        switch(sortOption){
            case AZ:
                options.selectByValue("az");
                break;
            case ZA:
                options.selectByValue("za");
                break;
            case LOHI:
                options.selectByValue("lohi");
                break;
            case HILO:
                options.selectByValue("hilo");
                break;
            default:
                throw new IllegalArgumentException("Invalid sort option");
        }
    }

    public void addItemToCart(int index){
        inventoryList.get(index).findElement(By.className("btn_primary")).click();
    }
    public void removeItemFromCart(int index){
        inventoryList.get(index).findElement(By.className("btn_secondary")).click();
    }

    public void clickOnItemUsingImage(int index){
        if(index <=-1)
            throw new IllegalArgumentException();
        inventoryList.get(index).findElement(By.cssSelector("img.inventory_item_img")).click();
    }

    public void clickOnItemUsingText(int index){
        if(index <=-1)
            throw new IllegalArgumentException();
        inventoryList.get(index).findElement(By.className("inventory_item_name")).click();
    }

    public String getItemName(int index){
        return inventoryList.get(index).findElement(By.className("inventory_item_name")).getText();
    }
    public String getItemDescription(int index){
        return inventoryList.get(index).findElement(By.className("inventory_item_desc")).getText();
    }
    public String getItemPrice(int index){
        return inventoryList.get(index).findElement(By.className("inventory_item_price")).getText();
    }
    public String getItemImage(int index){
        return inventoryList.get(index).findElement(By.cssSelector("img.inventory_item_img")).getAttribute("src");
    }
    public int getItemId(int index){
        return getProduct(index).getId();
    }

    public void clickOnSortButton(){
        sortButton.click();
    }

    public Product getProduct(int index){
        Product product = readProduct(inventoryList.get(index));
        product.setImg(getItemImage(index));
        return product;
    }
}
