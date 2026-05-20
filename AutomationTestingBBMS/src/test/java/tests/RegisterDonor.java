package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class RegisterDonor {
    WebDriver driver;

    @BeforeMethod
    public void setup()
    {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("http://localhost:5173/signup");
    }

    @Test
    public void testSignupDonor()
    {
        WebElement fullName = driver.findElement(By.id("fullName"));
        WebElement email = driver.findElement(By.id("email"));
        WebElement phone = driver.findElement(By.id("phone"));
        WebElement role = driver.findElement(By.id("role"));
        Select selectRole = new Select(role);
        selectRole.selectByVisibleText("Donor");
        WebElement password = driver.findElement(By.id("password"));
        WebElement confirmPassword = driver.findElement(By.id("confirmPassword"));

        fullName.sendKeys("Hrushant Motinge DONOR");
        email.sendKeys("astrophilemotinge04@gmail.com");
        phone.sendKeys("9876543214");
        role.sendKeys("Donor");
        password.sendKeys("Hrushant@2004");
        confirmPassword.sendKeys("Hrushant@2004");


        WebElement registerDonorBtn = driver.findElement(By.xpath("//button[text()='Create Account']"));
        registerDonorBtn.click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement success = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(), 'Registration successful')]")
        ));

        Assert.assertTrue(success.isDisplayed());
    }

    @AfterMethod
    public void close()
    {
        driver.quit();
    }

}
