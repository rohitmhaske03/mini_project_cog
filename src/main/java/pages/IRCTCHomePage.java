package pages;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class IRCTCHomePage {

	WebDriver driver;
	WebDriverWait wait;
	
	public IRCTCHomePage(WebDriver driver) {
		this.driver= driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		
		// TODO Auto-generated constructor stub
	}
	public void enterFromCity(String city) {
	    // 1. Locate the input box
	    WebElement fromInput = driver.findElement(By.cssSelector("input[aria-label='Enter From station. Input is Mandatory.']"));
	    
	    // 2. Clear any existing text and type the city to trigger the dropdown
	    fromInput.clear();
	    fromInput.sendKeys(city); 
	    
	    // 3. Wait for the specific dropdown option to become clickable, then click it
	    wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[contains(text(),'HYDERABAD DECAN - HYB')]"))).click();
	}
	
	public void enterToCity(String city) {
	    // 1. Locate the input box and store it in a WebElement variable
	    WebElement toInput = driver.findElement(By.cssSelector("input[aria-label='Enter To station. Input is Mandatory.']"));		
	    
	    // 2. Clear the field and type the city name to trigger the dropdown
	    toInput.clear();
	    toInput.sendKeys(city); 
	    
	    wait.until(ExpectedConditions.elementToBeClickable(
	        By.xpath("//span[contains(@class, 'ng-star-inserted') and contains(text(), 'PUNE JN - PUNE')]")
	    )).click();	}
	
//	public void selectDate(LocalDate journeyDate) {
//	    // 1. Format the date to DD/MM/YYYY
//	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//	    String dateString = journeyDate.format(formatter);
//
//	    // 2. Locate the element (using the XPath/CSS since ID 'jDate' is often hidden/dynamic)
//	    WebElement dateElement = driver.findElement(By.xpath("//p-calendar[@id='jDate']//input"));
//
//	    // 3. Use JavaScript Executor to set the value directly
//	    JavascriptExecutor js = (JavascriptExecutor) driver;
//	    js.executeScript("arguments[0].value='" + dateString + "';", dateElement);
//	    
//	    // 4. Trigger a 'blur' or 'input' event to ensure the site registers the change
//	    js.executeScript("arguments[0].dispatchEvent(new Event('input'))", dateElement);
//	}
	
	public void selectDateJS(LocalDate journeyDate) {
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	    String dateString = journeyDate.format(formatter);

	   
	    WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//p-calendar[@id='jDate']//input")));
	   
	    dateInput.click();
	    
	    // 2. Clear existing text using keyboard shortcuts (more reliable for Angular)
	    dateInput.sendKeys(Keys.CONTROL + "a");
	    dateInput.sendKeys(Keys.BACK_SPACE);
	    
	    // 3. Type the date from your Excel file
	    dateInput.sendKeys(dateString);
	    
	    // 4. CRITICAL STEP: Press TAB
	    // This triggers the 'blur' event, forcing Angular to sync the "visual text" 
	    // with the "internal model." Without this, it reverts to today's date on submit.
	    dateInput.sendKeys(Keys.TAB); 
	}
	
	public void selectClass(String className) {
	    WebElement classDropdown = driver.findElement(By.id("journeyClass"));
	    
	    classDropdown.click();
	    
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	    String xpathExpression = "//li[@aria-label='" + className + "']";
	    
	    try {
	        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpathExpression)));
	        option.click();
	        System.out.println("Selected Class: " + className);
	    } catch (Exception e) {
	        System.out.println("Error: Could not find class " + className + ". Ensure Excel data matches UI label exactly.");
	        throw e;
	    }
	}
	public void selectDisabilityQuota() {
	   
	    WebElement quotaDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.id("journeyQuota")));
	    quotaDropdown.click();

	    // 2. Locate and click the 'PERSON WITH DISABILITY' option
	    By disabilityOptionLocator = By.xpath("//li[@aria-label='PERSON WITH DISABILITY']");
	    
	    try {
	        WebElement disabilityOption = wait.until(ExpectedConditions.elementToBeClickable(disabilityOptionLocator));
	        disabilityOption.click();
	        System.out.println("Quota changed to PERSON WITH DISABILITY.");
	        
	        // 3. Handle the confirmation pop-up that IRCTC usually displays
	        handleConfirmationPopup();
	        
	    } catch (Exception e) {
	        System.out.println("Could not find the Disability Quota option: " + e.getMessage());
	        throw e;
	    }
	}

	/**
	 * Handles the IRCTC confirmation dialog that appears after selecting Disability Quota
	 */
	private void handleConfirmationPopup() {
	    try {
	        // Wait for the 'OK' button on the confirmation dialog
	        WebElement okButton = wait.until(ExpectedConditions.elementToBeClickable(
	            By.xpath("//button//span[contains(text(),'OK')] | //span[text()='OK']/parent::button")));
	        okButton.click();
	        System.out.println("Confirmation dialog accepted.");
	    } catch (TimeoutException e) {
	        System.out.println("Confirmation pop-up did not appear.");
	    }
	}
	
	
	public void selectDisabilityConcession() throws Exception {
	    try {
	        // 1. Locate the checkbox by ID: 'concessionBooking'
	        // This is the specific ID for the 'Person With Disability Concession' checkbox
	        WebElement disabilityCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("concessionBooking")));

	        // 2. Use JavaScript Executor to click (Guideline requirement)
	        // This bypasses any issues where the 'label' might be overlapping the 'input'
	        JavascriptExecutor js = (JavascriptExecutor) driver;
	        js.executeScript("arguments[0].click();", disabilityCheckbox);

	        // 3. Handle the Confirmation Dialog OK button (image_66661d.jpg)
	        // After clicking the checkbox, IRCTC displays a confirmation popup
	        try {
	        		Thread.sleep(3000);
	            WebElement okButton = wait.until(ExpectedConditions.elementToBeClickable(
	                By.xpath("//span[contains(@class, 'ui-button-text') and text()='OK']")));
	            okButton.click();
	            System.out.println("Disability checkbox selected and confirmation accepted.");
	        } catch (TimeoutException e) {
	            System.out.println("Confirmation pop-up did not appear, proceeding...");
	        }

	    } catch (Exception e) {
	        System.out.println("Failed to select Disability Concession Checkbox: " + e.getMessage());
	        throw e;
	    }
	    
	    
	}
	public void clickFindTrains() {
		driver.findElement(By.xpath("//button[normalize-space()='Search Trains']")).click();
		}
	
	
}
