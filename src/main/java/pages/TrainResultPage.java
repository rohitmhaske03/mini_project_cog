package pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TrainResultPage {
	WebDriver driver;
    WebDriverWait wait;

    public TrainResultPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /**
     * Waits for results and extracts train names using the CSS class 'train-heading'.
     */
    public List<String> getTrainNames() {
        By trainHeaderLocator = By.cssSelector(".train-heading");
        List<String> trainNames = new ArrayList<>();
        
        try {
            // Ensure the page has loaded results (image_63a080.png)
            wait.until(ExpectedConditions.visibilityOfElementLocated(trainHeaderLocator));
            List<WebElement> trains = driver.findElements(trainHeaderLocator);
            
            for (WebElement train : trains) {
                trainNames.add(train.getText().trim());
            }
        } catch (TimeoutException e) {
            System.out.println("No trains appeared in the results page.");
        }
        return trainNames;
    }
    
    public void closeBrowser() {
    	driver.quit();
    }
}