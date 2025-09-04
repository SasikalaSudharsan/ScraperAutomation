package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
 //import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TestCases {
    ChromeDriver driver;

    @Test
    public void testCase01() throws InterruptedException{
        //Navigate to url and click Hockey page title
        driver.get("https://www.scrapethissite.com/pages/");
        WebElement hockeyPageTitle = driver.findElement(By.xpath("//a[contains(text(),'Hockey Teams')]"));
        hockeyPageTitle.click(); 
        
        List<HashMap<String, Object>> datalist = new ArrayList<>();
        
        WebElement clickPage = driver.findElement(By.xpath("(//ul[@class='pagination']/li/a)[1]"));
        clickPage.click();
        
        for(int i=1; i<=5; i++){
            List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr[@class='team']"));
            for(WebElement row : rows){
                String teamName = row.findElement(By.xpath("./td[@class='name']")).getText();
                int year = Integer.parseInt(row.findElement(By.xpath("./td[@class='year']")).getText());
                
                double winsPercentage = Double.parseDouble(row.findElement(By.xpath("./td[contains(@class,'pct')]")).getText());
                long epochTime = System.currentTimeMillis()/1000;
                if(winsPercentage < 0.40){
                     HashMap<String, Object> dataMap = new HashMap<>();
                     dataMap.put("epochTime", epochTime);
                     dataMap.put("teamName", teamName);
                     dataMap.put("year", year);
                     dataMap.put("winsPercentage", winsPercentage);

                     datalist.add(dataMap);
                }
            }
            //Navigate to next page
            if(i<4){
                WebElement nextButton = driver.findElement(By.xpath("//a[@aria-label='Next']"));
                nextButton.click();

                Thread.sleep(4000);
            }
        }
        //Print the collected data
        for(HashMap<String, Object> map : datalist){
            System.out.println("Epoch time for scrap: "+map.get("epochTime")+", Team Name "+map.get("teamName")
            +", Year: "+map.get("year")+", win% "+map.get("winsPercentage"));
        }
        
        //Store the hashmap data in a json file
        ObjectMapper mapper = new ObjectMapper();
        try{
            String userdir = System.getProperty("user.dir");
            File filePath = new File(userdir+"/src/test/resources/hockey-team-data.json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(filePath, datalist);
            Assert.assertTrue(filePath.length() != 0);
        }catch(IOException e){
            e.printStackTrace();
        }
    }
    
    @Test
    public void testCase02(){
        driver.get("https://www.scrapethissite.com/pages/");
        WebElement oscarPageTitle = driver.findElement(By.xpath("//a[contains(text(),'Oscar Winning Films')]"));
        Wrappers.clickOnElement(driver, oscarPageTitle);

        Utilities.scrape(driver, "2015");
        Utilities.scrape(driver, "2014");
        Utilities.scrape(driver, "2013");
        Utilities.scrape(driver, "2012");
        Utilities.scrape(driver, "2011");
        Utilities.scrape(driver, "2010");
    }
    
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}