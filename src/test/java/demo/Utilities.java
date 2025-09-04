package demo;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import demo.wrappers.Wrappers;

import com.fasterxml.jackson.databind.ObjectMapper;

public class Utilities {
    public static void scrape(WebDriver driver, String year)
    {
        WebElement yearLink = driver.findElement(By.id(year));
        String yearText = yearLink.getText();
        System.out.println("Oscar winning films of the "+yearText);
        Wrappers.clickOnElement(driver, yearLink);
        
        List<HashMap<String, Object>> filmList = new ArrayList<>();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table[@class='table']")));
        int count =1;
        
        List<WebElement> filmRows = driver.findElements(By.xpath("//tr[@class='film']"));
        for(WebElement row: filmRows){
           boolean isWinner = false;
           String filmTitle = row.findElement(By.xpath("./td[@class='film-title']")).getText();
           String nominations = row.findElement(By.xpath("./td[@class='film-nominations']")).getText();
           String awards = row.findElement(By.xpath("./td[@class='film-awards']")).getText();
           
           if(count ==1){
               isWinner = true;
           }
           long epochTime = System.currentTimeMillis()/1000;
           
           HashMap<String, Object> filmMap = new HashMap<>();
           filmMap.put("epochTime", epochTime);
           filmMap.put("year", yearText);
           filmMap.put("filmTitle", filmTitle);
           filmMap.put("nominations", nominations);
           filmMap.put("awards", awards);
           filmMap.put("isWinner", isWinner);

           filmList.add(filmMap);
           count++;
        }
        //print the collected data
        for(HashMap<String, Object> map : filmList){
            System.out.println("Epoch time for scrape: "+map.get("epochTime")+", Year: "+map.get("year")+
            ", Film title: "+map.get("filmTitle")+", Nomination: "+ map.get("nominations")+
            ", Awards : "+map.get("awards")+", Best Picture: "+map.get("isWinner"));
        }
        //Store the hashmap data in a json file
        ObjectMapper mapper = new ObjectMapper();
        try{
            String userdir = System.getProperty("user.dir");
            File filePath = new File(userdir+"/src/test/resources/"+ year +"-oscar-winner-data.json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(filePath, filmList);
            Assert.assertTrue(filePath.length() != 0);
        }catch(IOException e){
            e.printStackTrace();
        }
    }
}
