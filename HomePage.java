package com.zivalms.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the ZivaLMS home page.
 * URL: http://automation-portal/ZIVALMS/
 *
 * Flow this page supports:
 * Start -> Upload Excel -> Run -> Report generated -> Completed
 *
 * NOTE: Update the By locators below once you inspect the real page's HTML.
 */
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ---- Locators (placeholders - update to match actual ZivaLMS DOM) ----
    private final By envSelect        = By.id("envSelect");         // <select> SIT / UAT
    private final By uploadExcelInput = By.id("uploadExcelInput");   // <input type="file">
    private final By uploadSubmitBtn  = By.id("uploadSubmitBtn");    // confirms the upload
    private final By runButton        = By.id("runButton");
    private final By statusLabel      = By.id("statusLabel");       // shows Start/Running/Completed
    private final By reportLink       = By.id("reportLink");        // link/button to generated report

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(runButton));
    }

    /** Step 0: Pick the environment (SIT or UAT) from the dropdown. */
    public void selectEnvironment(String env) {
        WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(envSelect));
        new Select(dropdown).selectByValue(env);
    }

    /** Step 1: Upload the Excel file that drives test data. */
    public void uploadExcel(String absoluteFilePath) {
        WebElement fileInput = wait.until(ExpectedConditions.presenceOfElementLocated(uploadExcelInput));
        fileInput.sendKeys(absoluteFilePath);

        if (isPresent(uploadSubmitBtn)) {
            driver.findElement(uploadSubmitBtn).click();
        }
    }

    /** Step 2: Click Run to kick off execution on the portal itself. */
    public void clickRun() {
        wait.until(ExpectedConditions.elementToBeClickable(runButton)).click();
    }

    /** Step 3: Poll the status label until it reaches "Completed" (or timeout). */
    public String waitForCompletion(Duration timeout) {
        WebDriverWait completionWait = new WebDriverWait(driver, timeout);
        completionWait.until(driver -> {
            String status = getStatusText();
            return status != null && status.equalsIgnoreCase("Completed");
        });
        return getStatusText();
    }

    public String getStatusText() {
        try {
            return driver.findElement(statusLabel).getText().trim();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isReportAvailable() {
        return isPresent(reportLink);
    }

    public void openReport() {
        wait.until(ExpectedConditions.elementToBeClickable(reportLink)).click();
    }

    private boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }
}
