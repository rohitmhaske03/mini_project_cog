package test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import org.testng.annotations.Test;
import Utils.ExelReader;
import Utils.ScreenShotUtil;
import base.DriverFactory;
import pages.IRCTCHomePage;
import pages.TrainResultPage;

public class IRCTCSearchTest {

    @Test
    public void SearchTrains() throws Exception {
        WebDriver driver = DriverFactory.getDriver("chrome");
        driver.get("https://www.irctc.co.in/nget/train-search");
        driver.manage().window().maximize();
        
        // Handle the initial information pop-up (if present)
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='OK']"))).click();
        } catch (Exception e) {
            System.out.println("Initial info pop-up not found.");
        }

        IRCTCHomePage homepage = new IRCTCHomePage(driver);
        
        // Read test data
        String fromcity = ExelReader.getCellValue("rescouces/testdata1.xlsx", "Sheet1", 1, 0);
        String toCity = ExelReader.getCellValue("rescouces/testdata1.xlsx", "Sheet1", 1, 1);
        String className = ExelReader.getCellValue("rescouces/testdata1.xlsx", "Sheet1", 1, 2);
//        int daysAfter = Integer.parseInt(ExelReader.getCellValue("rescouces/testdata1.xlsx", "Sheet1", 1, 3));
        int daysAfter = Integer.parseInt(ExelReader.getCellValue("rescouces/testdata1.xlsx", "Sheet1", 1, 3));
       
      
        homepage.enterFromCity(fromcity);
        homepage.enterToCity(toCity);
        
//        LocalDate journeyDate = LocalDate.now().plusDays(daysAfter);
//        homepage.selectDate(journeyDate);
        
        LocalDate journeyDate = LocalDate.now().plusDays(daysAfter); // Current date + Excel value
        homepage.selectDateJS(journeyDate);
        homepage.selectClass(className);
        homepage.selectDisabilityQuota();
//        homepage.
        homepage.selectDisabilityConcession();
        homepage.clickFindTrains();
        
        // Results
        TrainResultPage resultpage = new TrainResultPage(driver);
        List<String> trains = resultpage.getTrainNames();
        
        System.out.println("Number of Trains Found: " + trains.size());
        
        System.out.println("--------------------------------------------------");
        System.out.printf("%-20s | %-10s%n", "TRAIN NAME", "TRAIN NO");
        System.out.println("--------------------------------------------------");

        for (String train : trains) {
            // Escape the parenthesis and remove the closing one
            String[] parts = train.split(" \\("); 
            if (parts.length >= 2) {
                String trainName = parts[0].trim();
                String trainNo = parts[1].replace(")", "").trim();
                
                // Print formatted table row
                System.out.printf("%-20s | %-10s%n", trainName, trainNo);
            }
        }
        System.out.println("--------------------------------------------------");
//        trains.forEach(System.out::println);
        
     // 1. Create a timestamp string
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        // 2. Pass it to your utility
        ScreenShotUtil.captureScreenshot(driver, "results/screenshots/trainResults_" + timestamp + ".png");//        driver.quit();
    
        resultpage.closeBrowser();
    }
    
    
}