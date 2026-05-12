package ems;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AddEmployeeTest extends BaseTest {

    @Test
    public void shouldAddEmployeeWithValidDetails() {
        loginAsAdmin();
        resetEmployeeStorageToEmpty();
        driver.navigate().refresh();

        String employeeName = "Priya Sharma";
        String employeeEmail = uniqueEmail("priya.sharma");

        // Fill the add employee form with valid data.
        wait.until(driver -> driver.findElement(By.id("employeeName")).isDisplayed());
        driver.findElement(By.id("employeeName")).sendKeys(employeeName);
        driver.findElement(By.id("employeeEmail")).sendKeys(employeeEmail);
        driver.findElement(By.id("employeeDepartment")).sendKeys("Engineering");
        driver.findElement(By.id("employeeRole")).sendKeys("QA Engineer");
        driver.findElement(By.id("employeeSalary")).sendKeys("75000");
        setDateInput(By.id("employeeJoinDate"), "2026-05-12");
        driver.findElement(By.cssSelector("#employeeForm button[type='submit']")).click();

        // Confirm the new employee appears in the table and statistics update.
        wait.until(driver -> driver.findElement(By.id("employeeTableBody")).getText().contains(employeeEmail));
        Assert.assertTrue(driver.findElement(By.id("employeeTableBody")).getText().contains(employeeName));
        Assert.assertEquals(driver.findElement(By.id("totalEmployees")).getText(), "1");
    }
}
