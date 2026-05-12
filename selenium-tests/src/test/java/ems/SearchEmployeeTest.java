package ems;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchEmployeeTest extends BaseTest {

    @Test
    public void shouldSearchEmployeeByName() {
        loginAsAdmin();

        String employeeName = "Aisha Rao";

        // Search within existing seeded employees.
        wait.until(driver -> driver.findElement(By.id("searchEmployee")).isDisplayed());
        driver.findElement(By.id("searchEmployee")).sendKeys(employeeName);

        wait.until(driver -> driver.findElement(By.id("employeeTableBody")).getText().contains(employeeName));
        String tableText = driver.findElement(By.id("employeeTableBody")).getText();

        Assert.assertTrue(tableText.contains(employeeName), "Searched employee should be visible.");
        Assert.assertFalse(driver.findElement(By.id("emptyState")).isDisplayed(), "Empty state should not appear.");
    }
}
