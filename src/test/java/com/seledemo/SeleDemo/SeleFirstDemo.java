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
        // SETUP CHROME DRIVER
        // ========================================================
        WebDriverManager.chromedriver().setup();

        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();

        // ========================================================
        // OPEN GOOGLE
        // ========================================================
        driver.get("https://google.com");

        // ========================================================
        // OPEN YOUTUBE IN NEW TAB
        // ========================================================
        WebDriver newTab = driver.switchTo().newWindow(WindowType.TAB);

        newTab.get("https://www.youtube.com");

        // ========================================================
        // WAIT OBJECT
        // ========================================================
        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );

        // ========================================================
        // LOCATE YOUTUBE SEARCH BOX
        // ========================================================
        WebElement searchBox = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.name("search_query")
                )
        );

        // ========================================================
        // SEARCH FOR VIDEO
        // ========================================================
        searchBox.sendKeys("Selenium automation");

        // ========================================================
        // WAIT FOR SEARCH SUGGESTIONS
        // ========================================================
        List<WebElement> suggestions = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath(
                                "//span[contains(@class,'ytSuggestionComponentBold')]"
                        )
                )
        );

        System.out.println(
                "Suggestions found: " + suggestions.size()
        );

        // ========================================================
        // CLICK FIRST SUGGESTION
        // ========================================================
        if (!suggestions.isEmpty()) {

            suggestions.get(0).click();

            System.out.println("First suggestion clicked.");

        } else {

            System.out.println("No suggestions found!");
        }

        // ========================================================
        // WAIT FOR VIDEO TITLES
        // ========================================================
        WebDriverWait videoWait = new WebDriverWait(
                driver,
                Duration.ofSeconds(30)
        );

        List<WebElement> videoTitles = videoWait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//a[@id='video-title']")
                )
        );

        System.out.println(
                "Videos found: " + videoTitles.size()
        );

        // ========================================================
        // CLICK FIRST VIDEO
        // ========================================================
        if (!videoTitles.isEmpty()) {

            WebElement videoToClick = videoTitles.get(0);

            // Scroll video into view
            JavascriptExecutor js =
                    (JavascriptExecutor) driver;

            js.executeScript(
                    "arguments[0].scrollIntoView({block:'center'});",
                    videoToClick
            );

            // Wait until clickable
            WebDriverWait waitClick = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(15)
            );

            waitClick.until(
                    ExpectedConditions.elementToBeClickable(videoToClick)
            );

            // Click video
            videoToClick.click();

            System.out.println("Video clicked.");

            // ====================================================
            // HANDLE YOUTUBE ADS
            // ====================================================

            System.out.println("Monitoring for Skip Ad button...");

            /*
             * YouTube can show:
             *
             * Ad 1
             *    ↓
             * Skip Ad
             *
             * Then:
             *
             * Ad 2
             *    ↓
             * Skip Ad
             *
             * The button can also be removed and recreated
             * dynamically.
             *
             * Therefore, instead of locating the button only once,
             * we repeatedly search for it.
             */

            long endTime =
                    System.currentTimeMillis() + 120000; // 2 minutes

            By skipAdButton = By.xpath(
                    "//button[" +
                    "contains(@class,'ytp-ad-skip-button')" +
                    " or " +
                    "contains(@class,'ytp-ad-skip-button-modern')" +
                    "]"
            );

            while (System.currentTimeMillis() < endTime) {

                try {

                    // --------------------------------------------
                    // FIND SKIP AD BUTTON
                    // --------------------------------------------
                    List<WebElement> skipButtons =
                            driver.findElements(skipAdButton);

                    // --------------------------------------------
                    // CHECK ALL FOUND BUTTONS
                    // --------------------------------------------
                    for (WebElement skipButton : skipButtons) {

                        try {

                            if (skipButton.isDisplayed()
                                    && skipButton.isEnabled()) {

                                System.out.println(
                                        "Skip Ad button detected!"
                                );

                                // --------------------------------
                                // TRY NORMAL SELENIUM CLICK
                                // --------------------------------
                                try {

                                    skipButton.click();

                                    System.out.println(
                                            "Skip Ad clicked successfully!"
                                    );

                                }

                                // --------------------------------
                                // IF NORMAL CLICK FAILS
                                // USE JAVASCRIPT CLICK
                                // --------------------------------
                                catch (Exception clickException) {

                                    System.out.println(
                                            "Normal click failed."
                                    );

                                    System.out.println(
                                            "Trying JavaScript click..."
                                    );

                                    JavascriptExecutor jsExecutor =
                                            (JavascriptExecutor) driver;

                                    jsExecutor.executeScript(
                                            "arguments[0].click();",
                                            skipButton
                                    );

                                    System.out.println(
                                            "Skip Ad clicked using JavaScript!"
                                    );
                                }

                                // We clicked a button.
                                // No need to check the remaining
                                // elements in this iteration.
                                break;
                            }

                        } catch (Exception elementException) {

                            /*
                             * YouTube may refresh/recreate the
                             * element while we are checking it.
                             *
                             * Ignore it and search again.
                             */

                            System.out.println(
                                    "Skip button changed. Searching again..."
                            );
                        }
                    }

                } catch (Exception e) {

                    /*
                     * Ignore temporary Selenium/YouTube DOM issues.
                     */
                }

                // --------------------------------------------
                // CHECK AGAIN AFTER 500 MILLISECONDS
                // --------------------------------------------
                Thread.sleep(500);
            }

            System.out.println(
                    "Finished monitoring for Skip Ad button."
            );

        } else {

            System.out.println(
                    "No videos found to click."
            );
        }

        // ========================================================
        // OPTIONAL:
        // KEEP BROWSER OPEN
        // ========================================================
        // Thread.sleep(10000);

        // If you want to close the browser after execution:
        // driver.quit();
    }
}
