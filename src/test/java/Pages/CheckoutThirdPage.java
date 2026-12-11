package Pages;

import Base.BaseTest;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class CheckoutThirdPage extends BaseTest {
    public CheckoutThirdPage(){
        PageFactory.initElements(driver, this);
    }

    @FindBy(className = "complete-header")
    public WebElement completeText;

    @FindBy(id = "back-to-products")
    public WebElement finishButton;

    @FindBy(id = "generate-pdf-order")
    public WebElement generatePdfButton;

    public String expectedCompleteText = "Thank you for your order!";

    public void clickOnFinishButton(){
        finishButton.click();
    }
    public void clickOnGeneratePdfButton(){
        generatePdfButton.click();
    }
}
