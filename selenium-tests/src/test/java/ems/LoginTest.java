package ems;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void shouldLoginWithValidCredentials() {
        openLoginPage();

        wait.until(driver -> driver.findElement(usernameInput).isDisplayed());
        driver.findElement(usernameInput).sendKeys("admin");
        driver.findElement(passwordInput).sendKeys("admin123");
        driver.findElement(loginButton).click();

        // Verify successful navigation and dashboard content.
        wait.until(driver -> driver.getCurrentUrl().contains("dashboard.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard.html"), "User should be redirected to dashboard.");
        Assert.assertTrue(driver.findElement(By.id("employeeForm")).isDisplayed(), "Employee form should be visible.");
    }
}
