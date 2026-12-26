package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class CatalogPage extends WebPage {
    private static final String CARD = "article.product_pod";
    private static final String TITLE = CARD + " h3 a";

    public CatalogPage(WebDriver driver) { super(driver); }

    public void open() {
        driver.get(System.getProperty("baseUrl", "https://books.toscrape.com/"));
    }

    public String heading() { return visible(".page-header h1").getText(); }
    public String firstTitle() { return visible(TITLE).getDomAttribute("title"); }
    public String firstPrice() { return visible(CARD + " .price_color").getText(); }
    public String position() { return visible(".pager .current").getText(); }

    public int count() {
        visible(CARD);
        return driver.findElements(By.cssSelector(CARD)).size();
    }

    public void choose(String category) { follow(By.linkText(category)); }
    public void next() { follow(By.cssSelector(".next a")); }
    public void previous() { follow(By.cssSelector(".previous a")); }

    public BookPage openFirst() {
        follow(By.cssSelector(TITLE));
        return new BookPage(driver);
    }
}
