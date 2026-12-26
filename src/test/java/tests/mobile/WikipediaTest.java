package tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.net.MalformedURLException;
import org.testng.annotations.*;
import pages.mobile.WikipediaScreen;
import static org.testng.Assert.*;

public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaScreen wiki;

    @BeforeMethod
    public void start() throws MalformedURLException {
        var options = new UiAutomator2Options()
                .setDeviceName("Android")
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.main.MainActivity,org.wikipedia.onboarding.*")
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        String udid = System.getProperty("udid", "");
        if (!udid.isBlank()) options.setUdid(udid);
        var server = URI.create(System.getProperty("appiumUrl", "http://127.0.0.1:4723"));
        driver = new AndroidDriver(server.toURL(), options);
        wiki = new WikipediaScreen(driver);
        wiki.openSearch();
    }

    @Test
    public void searchStartsWithEmptyInput() {
        assertTrue(wiki.isInputFocused(), "Search should accept input");
        assertFalse(wiki.hasClearButton(), "Empty search should not offer to clear text");
    }

    @Test
    public void partialQueryFindsArticle() {
        wiki.type("Eiffel Tow");
        assertEquals(wiki.resultTitle("Eiffel Tower"), "Eiffel Tower");
    }

    @Test
    public void replacingQueryUpdatesResults() {
        wiki.type("Earth");
        assertEquals(wiki.resultTitle("Earth"), "Earth");
        wiki.type("Saturn");
        assertEquals(wiki.resultTitle("Saturn"), "Saturn");
        assertFalse(wiki.hasResult("Earth"), "Previous results are still visible");
    }

    @Test
    public void articleHasSelectedTitle() {
        wiki.type("Mount Everest");
        wiki.openResult("Mount Everest");
        assertEquals(wiki.articleHeading("Mount Everest"), "Mount Everest");
    }

    @AfterMethod(alwaysRun = true)
    public void stop() {
        if (driver != null) driver.quit();
    }
}
