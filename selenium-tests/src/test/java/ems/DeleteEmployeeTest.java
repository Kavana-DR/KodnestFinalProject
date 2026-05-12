package ems;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DeleteEmployeeTest extends BaseTest {

    @Test
    public void shouldDeleteEmployeeFromTable() {
        loginAsAdmin();
        resetEmployeeStorageToEmpty();
        driver.navigate().refresh();

        String employeeName = "Arjun Nair";
        String employeeEmail = uniqueEmail("arjun.nair");

        // Create a known employee record for the delete scenario.
        wait.until(driver -> driver.findElement(By.id("employeeName")).isDisplayed());
        driver.findElement(By.id("employeeName")).sendKeys(employeeName);
        driver.findElement(By.id("employeeEmail")).sendKeys(employeeEmail);
        driver.findElement(By.id("employeeDepartment")).sendKeys("Operations");
        driver.findElement(By.id("employeeRole")).sendKeys("Operations Lead");
        driver.findElement(By.id("employeeSalary")).sendKeys("68000");
        setDateInput(By.id("employeeJoinDate"), "2026-05-12");
        driver.findElement(By.cssSelector("#employeeForm button[type='submit']")).click();

        wait.until(driver -> driver.findElement(By.id("employeeTableBody")).getText().contains(employeeEmail));
        driver.findElement(By.cssSelector(".delete-btn")).click();

        // Verify the record was removed from the table and the empty state appears.
        wait.until(driver -> !driver.findElement(By.id("employeeTableBody")).getText().contains(employeeEmail));
        Assert.assertFalse(driver.findElement(By.id("employeeTableBody")).getText().contains(employeeName));
        Assert.assertTrue(driver.findElement(By.id("emptyState")).isDisplayed(), "Empty state should appear after deletion.");
    }
}
