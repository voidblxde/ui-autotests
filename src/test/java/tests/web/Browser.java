package tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;

final class Browser {
    static WebDriver create() {
        return switch (System.getProperty("browser", "edge")) {
            case "edge" -> new EdgeDriver(configure(new EdgeOptions()));
            case "chrome" -> new ChromeDriver(configure(new ChromeOptions()));
            default -> throw new IllegalArgumentException("Expected -Dbrowser=edge or chrome");
        };
    }

    private static <T extends ChromiumOptions<T>> T configure(T options) {
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        return options;
    }
}
