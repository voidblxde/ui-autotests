package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class BookPage extends WebPage {
    BookPage(WebDriver driver) { super(driver); }

    public String title() { return visible(".product_main h1").getText(); }
    public String price() { return visible(".product_main .price_color").getText(); }
    public String upc() { return visible("table.table-striped tr:first-child td").getText(); }
    public void returnToCategory() { follow(By.cssSelector(".breadcrumb li:nth-last-child(2) a")); }
}
