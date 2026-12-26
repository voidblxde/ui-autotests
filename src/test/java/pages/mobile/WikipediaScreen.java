package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WikipediaScreen {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By SKIP = By.xpath("//*[@text='Skip']");
    private static final By TAB = By.xpath("//*[@text='Search']");
    private static final By WIDGET_CLOSE = AppiumBy.accessibilityId("Close");
    private static final By SEARCH = id("search_text_view");
    private static final By INPUT = id("search_src_text");
    private static final By CLEAR = id("search_close_btn");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaScreen(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        wait.ignoring(StaleElementReferenceException.class);
    }

    private static By id(String name) {
        return AppiumBy.id("org.wikipedia:id/" + name);
    }

    public void openSearch() {
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(FORWARD),
                ExpectedConditions.visibilityOfElementLocated(TAB)));
        if (shown(FORWARD)) {
            for (String next : new String[]{"Data & Privacy", "Read in more than 300 languages", "Follow your curiosity"}) {
                click(FORWARD);
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@text='" + next + "' or @content-desc='" + next + "']")));
            }
            click(SKIP);
        }
        if (!shown(SEARCH)) click(TAB);
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(WIDGET_CLOSE),
                ExpectedConditions.visibilityOfElementLocated(SEARCH)));
        if (shown(WIDGET_CLOSE)) click(WIDGET_CLOSE);
        click(SEARCH);
        wait.until(ExpectedConditions.visibilityOfElementLocated(INPUT));
    }

    public boolean isInputFocused() {
        return wait.until(ExpectedConditions.attributeToBe(INPUT, "focused", "true"));
    }

    public boolean hasClearButton() { return shown(CLEAR); }

    public void type(String query) {
        if (shown(CLEAR)) driver.findElement(INPUT).clear();
        wait.until(ExpectedConditions.elementToBeClickable(INPUT)).sendKeys(query);
        wait.until(ExpectedConditions.attributeToBe(INPUT, "text", query));
    }

    private By result(String title) {
        return By.xpath("//*[@resource-id='org.wikipedia:id/fragment_search_results']//*[@text='" + title + "']");
    }

    public String resultTitle(String title) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(result(title))).getText();
    }

    public boolean hasResult(String title) { return shown(result(title)); }
    public void openResult(String title) { click(result(title)); }

    public String articleHeading(String expected) {
        // Restrict the check to article content, never the search field or result row.
        By heading = By.xpath("//android.webkit.WebView//*[@text='" + expected + "'][1]");
        WebElement label = wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        String text = label.getText();
        return text == null || text.isBlank() ? label.getAttribute("content-desc") : text;
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private boolean shown(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
}
