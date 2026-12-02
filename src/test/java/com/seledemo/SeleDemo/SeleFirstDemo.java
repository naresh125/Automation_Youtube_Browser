package com.seledemo.SeleDemo;

import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

public class SeleFirstDemo {

    @Test
    public void openGoogle() throws InterruptedException {

        // ========================================================
        // 1. SETUP CHROME DRIVER
        // ========================================================
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        try {
            // ========================================================
            // 2. OPEN GOOGLE & SWITCH TO NEW TAB FOR YOUTUBE
            // ========================================================
            driver.get("https://google.com");

            driver.switchTo().newWindow(WindowType.TAB);
            driver.get("https://www.youtube.com");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // ========================================================
            // 3. LOCATE SEARCH BOX AND ENTER QUERY
            // ========================================================
            WebElement searchBox = wait.until(
                    ExpectedConditions.elementToBeClickable(By.name("search_query"))
            );
            searchBox.sendKeys("Selenium automation");

            // ========================================================
            // 4. WAIT FOR SUGGESTIONS AND CLICK FIRST ONE
            // ========================================================
            List<WebElement> suggestions = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(
                            By.xpath("//span[contains(@class,'ytSuggestionComponentBold')]")
                    )
            );
            System.out.println("Suggestions found: " + suggestions.size());

            if (!suggestions.isEmpty()) {
                suggestions.get(0).click();
                System.out.println("First suggestion clicked.");
            } else {
                System.out.println("No suggestions found!");
            }

            // ========================================================
            // 5. WAIT FOR VIDEO RESULTS AND CLICK FIRST VIDEO
            // ========================================================
            List<WebElement> videoTitles = wait.until(
                    ExpectedConditions.presenceOfAllElementsLocatedBy(
                            By.xpath("//a[@id='video-title']")
                    )
            );
            System.out.println("Videos found: " + videoTitles.size());

            if (!videoTitles.isEmpty()) {
                WebElement videoToClick = videoTitles.get(0);

                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", videoToClick);

                WebDriverWait waitClick = new WebDriverWait(driver, Duration.ofSeconds(15));
                waitClick.until(ExpectedConditions.elementToBeClickable(videoToClick)).click();
                System.out.println("Video clicked.");
            } else {
                System.out.println("No videos found to click.");
                return;
            }

            // ========================================================
            // 6. MONITOR AND CLICK YOUTUBE SKIP AD BUTTON
            // ========================================================
            System.out.println("Monitoring for Skip Ad button...");

            // Covers classic, modern, and text-based YouTube Skip buttons
            By skipAdLocator = By.xpath(
                    "//button[contains(@class,'ytp-ad-skip-button') " +
                    "or contains(@class,'ytp-ad-skip-button-modern') " +
                    "or contains(@class,'ytp-skip-ad-button') " +
                    "or .//div[contains(text(),'Skip')]]"
            );

            // Monitor for up to 60 seconds (handles double ads)
            long endTime = System.currentTimeMillis() + 60000;
            int adsSkipped = 0;

            while (System.currentTimeMillis() < endTime) {
                List<WebElement> skipButtons = driver.findElements(skipAdLocator);

                for (WebElement skipBtn : skipButtons) {
                    try {
                        if (skipBtn.isDisplayed() && skipBtn.isEnabled()) {
                            System.out.println("Skip Ad button appeared! Attempting to click...");
                            try {
                                skipBtn.click();
                                adsSkipped++;
                                System.out.println("Skip Ad clicked via Selenium! Total skipped: " + adsSkipped);
                            } catch (Exception e) {
                                // Fallback to JavaScript click if an overlay blocks normal click
                                JavascriptExecutor js = (JavascriptExecutor) driver;
                                js.executeScript("arguments[0].click();", skipBtn);
                                adsSkipped++;
                                System.out.println("Skip Ad clicked via JavaScript! Total skipped: " + adsSkipped);
                            }
                            // Short pause to let the next ad or main video load
                            Thread.sleep(2000);
                        }
                    } catch (Exception ignored) {
                        // Button may disappear if ad ends naturally; continue checking
                    }
                }

                // Exit loop early once the main video starts playing without ads
                boolean isAdPlaying = !driver.findElements(By.cssSelector(".ad-showing")).isEmpty();
                if (!isAdPlaying && adsSkipped > 0) {
                    System.out.println("Main video is now playing. Exiting ad monitor.");
                    break;
                }

                Thread.sleep(1000); // Poll every 1 second
            }

            // Keep video playing for 5 seconds so you can verify it works
            Thread.sleep(5000);

        } finally {
            // Cleanly close the browser after test finishes
            driver.quit();
            System.out.println("Browser closed.");
        }
    }
}
