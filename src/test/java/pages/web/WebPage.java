package pages.web;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

abstract class WebPage {
    protected final WebDriver driver;
    private final WebDriverWait wait;

    WebPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    protected WebElement visible(String css) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css)));
    }

    protected void follow(By link) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(link));
        element.click();
        wait.until(ExpectedConditions.stalenessOf(element));
    }
}
