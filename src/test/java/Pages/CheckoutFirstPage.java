package Pages;

import Base.BaseTest;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class CheckoutFirstPage extends BaseTest {
    public CheckoutFirstPage() {
        PageFactory.initElements(driver, this);
    }

    @FindBy(id = "first-name")
    public WebElement firstNameField;
    @FindBy(id = "last-name")
    public WebElement lastNameField;
    @FindBy(id = "postal-code")
    public WebElement postalCodeField;
    @FindBy(id = "continue")
    public WebElement continueButton;
    @FindBy(id = "cancel")
    public WebElement cancelButton;
    @FindBy(className = "error-message-container")
    public WebElement errorMessage;
    @FindBy(className = "error-button")
    public WebElement errorDismissButton;


    public void inputFirstName(String firstName){
        firstNameField.sendKeys(firstName);
    }
    public void inputLastName(String lastName){
        lastNameField.sendKeys(lastName);
    }
    public void inputPostalCode(String postalCode){
        postalCodeField.sendKeys(postalCode);
    }
    public void clickContinueButton(){
        continueButton.click();
    }
    public void clickCancelButton(){
        cancelButton.click();
    }
}
