package qa.tests.web;

import qa.pages.web.CatalogPage;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class CatalogTest {
    private static final String FEATURED_BOOK = "A Light in the Attic";

    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeMethod
    private void openCatalog() {
        final var options = new ChromeOptions().addArguments("--headless", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        catalog = new CatalogPage(driver);
        catalog.open();
    }

    @AfterMethod(alwaysRun = true)
    private void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void shouldShowBookCardsWhenCatalogOpens() {
        final var titles = catalog.bookTitles();

        assertEquals(catalog.heading(), "All products", "Catalog heading");
        assertEquals(titles.size(), 20, "Number of visible books");
        assertEquals(titles.get(0), FEATURED_BOOK, "First book");
        assertEquals(catalog.firstCoverTitle(), FEATURED_BOOK, "First book cover");
        assertTrue(catalog.firstCoverIsLoaded(), "First book cover should load");
        assertEquals(catalog.firstPrice(), "£51.77", "First book price");
    }

    @Test
    public void shouldShowTravelBooksWhenTravelCategoryIsSelected() {
        catalog.openTravelCategory();
        final var titles = catalog.bookTitles();

        assertEquals(catalog.heading(), "Travel", "Category heading");
        assertEquals(catalog.path(), "/catalogue/category/books/travel_2/index.html", "Category URL path");
        assertTrue(titles.contains("It's Only the Himalayas"), "Expected travel book is missing");
    }

    @Test
    public void shouldShowBookDetailsWhenCatalogItemIsOpened() {
        final var book = catalog.openBook(FEATURED_BOOK);

        assertEquals(book.title(), FEATURED_BOOK, "Book title");
        assertEquals(book.price(), "£51.77", "Book price");
        assertEquals(book.availability(), "In stock (22 available)", "Book availability");
    }

    @Test
    public void shouldChangeBookListWhenNavigatingBetweenCatalogPages() {
        final var firstPageTitles = catalog.bookTitles();
        assertEquals(catalog.pageNumber(), "Page 1 of 50", "Initial page");

        catalog.nextPage();
        final var secondPageTitles = catalog.bookTitles();

        assertEquals(catalog.pageNumber(), "Page 2 of 50", "Next page");
        assertEquals(secondPageTitles.get(0), "In Her Wake", "First book on page two");
        assertTrue(secondPageTitles.stream().noneMatch(firstPageTitles::contains),
                "Page two should contain a different set of books");

        catalog.previousPage();

        assertEquals(catalog.pageNumber(), "Page 1 of 50", "Previous page");
        assertEquals(catalog.bookTitles(), firstPageTitles, "Books after returning to page one");
    }
}
