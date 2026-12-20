package qa.pages.web;

import qa.pages.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.List;

public final class CatalogPage extends BasePage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CATALOG = By.cssSelector("ol.row");
    private static final By BOOK_LINK = By.cssSelector(".product_pod h3 a");
    private static final By FIRST_COVER = By.cssSelector(".product_pod .image_container img");
    private static final By FIRST_PRICE = By.cssSelector(".product_pod .price_color");
    private static final By PAGE_NUMBER = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".pager .next a");
    private static final By PREVIOUS = By.cssSelector(".pager .previous a");

    private final WebDriver driver;

    public CatalogPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
    }

    public void open() {
        driver.get(System.getProperty("web.url", "https://books.toscrape.com/"));
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public List<String> bookTitles() {
        return visible(CATALOG).findElements(BOOK_LINK).stream()
                .filter(WebElement::isDisplayed)
                .map(link -> link.getDomAttribute("title"))
                .toList();
    }

    public String firstCoverTitle() {
        return visible(FIRST_COVER).getDomAttribute("alt");
    }

    public boolean firstCoverIsLoaded() {
        return Integer.parseInt(visible(FIRST_COVER).getDomProperty("naturalWidth")) > 0;
    }

    public String firstPrice() {
        return visible(FIRST_PRICE).getText();
    }

    public void openTravelCategory() {
        click(By.linkText("Travel"));
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public ProductPage openBook(String title) {
        click(By.cssSelector(".product_pod h3 a[title=\"" + title + "\"]"));
        return new ProductPage(driver);
    }

    public void nextPage() {
        click(NEXT);
    }

    public void previousPage() {
        click(PREVIOUS);
    }

    public String pageNumber() {
        return visible(PAGE_NUMBER).getText();
    }
}
