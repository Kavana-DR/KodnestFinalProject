package ems;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;

    protected final By usernameInput = By.id("username");
    protected final By passwordInput = By.id("password");
    protected final By loginButton = By.cssSelector("#loginForm button[type='submit']");

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        // Uses ChromeDriver through Selenium. Keep chromedriver available on PATH if Selenium Manager is disabled.
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void openLoginPage() {
        driver.get("https://kodnest-final-project.vercel.app/");
    }

    protected void loginAsAdmin() {
        openLoginPage();
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).sendKeys("admin");
        driver.findElement(passwordInput).sendKeys("admin123");
        driver.findElement(loginButton).click();
        wait.until(ExpectedConditions.urlContains("dashboard.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("employeeForm")));
    }

    protected void resetEmployeeStorageToEmpty() {
        ((JavascriptExecutor) driver).executeScript("localStorage.setItem('ems_employees', '[]');");
    }

    protected void setDateInput(By locator, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', { bubbles: true })); arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                driver.findElement(locator),
                value);
    }

    protected String resolveAppFile(String fileName) {
        Path currentDir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        Path projectRootFile = currentDir.resolve(fileName);
        Path parentRootFile = currentDir.getParent() == null ? projectRootFile : currentDir.getParent().resolve(fileName);

        if (Files.exists(projectRootFile)) {
            return projectRootFile.toUri().toString();
        }

        return parentRootFile.toUri().toString();
    }

    protected String uniqueEmail(String prefix) {
        return prefix + System.currentTimeMillis() + "@company.com";
    }
}
