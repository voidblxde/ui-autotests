package tests.web;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import pages.web.CatalogPage;
import pages.web.BookPage;
import static org.testng.Assert.*;

public class CatalogTest {
    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeMethod
    public void start() {
        driver = Browser.create();
        catalog = new CatalogPage(driver);
        catalog.open();
    }

    @Test
    public void firstPageListsTwentyBooks() {
        assertEquals(catalog.heading(), "All products");
        assertEquals(catalog.count(), 20);
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][]{{"Travel", "It's Only the Himalayas"}, {"Poetry", "A Light in the Attic"}};
    }

    @Test(dataProvider = "categories")
    public void categoryContainsExpectedBook(String name, String title) {
        catalog.choose(name);
        assertEquals(catalog.heading(), name);
        assertEquals(catalog.firstTitle(), title);
    }

    @Test
    public void nextPageChangesBooks() {
        String first = catalog.firstTitle();
        catalog.next();
        assertEquals(catalog.position(), "Page 2 of 50");
        assertNotEquals(catalog.firstTitle(), first);
    }

    @Test
    public void previousPageRestoresSelection() {
        String first = catalog.firstTitle();
        catalog.next();
        catalog.previous();
        assertEquals(catalog.position(), "Page 1 of 50");
        assertEquals(catalog.firstTitle(), first);
    }

    @Test
    public void detailsMatchCatalog() {
        String title = catalog.firstTitle();
        String price = catalog.firstPrice();
        BookPage book = catalog.openFirst();
        assertEquals(book.title(), title);
        assertEquals(book.price(), price);
        assertEquals(book.upc(), "a897fe39b1053632");
    }

    @Test
    public void breadcrumbReturnsToCategory() {
        catalog.choose("Travel");
        catalog.openFirst().returnToCategory();
        assertEquals(catalog.heading(), "Travel");
        assertEquals(catalog.count(), 11);
    }

    @AfterMethod(alwaysRun = true)
    public void stop() {
        if (driver != null) driver.quit();
    }
}
