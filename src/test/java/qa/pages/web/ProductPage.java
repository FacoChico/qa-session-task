package qa.pages.web;

import qa.pages.BasePage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class ProductPage extends BasePage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");

    ProductPage(WebDriver driver) {
        super(driver);
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public String price() {
        return visible(PRICE).getText();
    }

    public String availability() {
        return visible(AVAILABILITY).getText();
    }
}
