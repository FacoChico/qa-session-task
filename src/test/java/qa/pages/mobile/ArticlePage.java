package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.remote.RemoteWebElement;

import java.util.Map;

public final class ArticlePage extends MobilePage {
    private static final By ARTICLE = By.xpath("//android.webkit.WebView[@scrollable='true']");
    private static final By TITLE = By.xpath("//*[@resource-id='pcs']//android.view.View[@heading='true']");
    private static final By COMPONENTS = By.xpath("//*[@resource-id='Components' and @heading='true']");
    private static final By YEAR_IN_REVIEW = AppiumBy.accessibilityId("Explore your Wikipedia Year in Review");
    private static final int MAX_SCROLLS = 6;

    private final AndroidDriver driver;

    ArticlePage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
        dismissPopupBefore(TITLE, YEAR_IN_REVIEW);
    }

    public String title() {
        return visible(TITLE).getText();
    }

    public boolean componentsAreVisible() {
        return isVisible(COMPONENTS);
    }

    public void scrollToComponents() {
        final var webView = (RemoteWebElement) visible(ARTICLE);
        for (var scrolls = 0; scrolls < MAX_SCROLLS && !componentsAreVisible(); scrolls++) {
            final var canScrollFurther = driver.executeScript("mobile: scrollGesture", Map.of(
                    "elementId", webView.getId(),
                    "direction", "down",
                    "percent", 0.65
            ));
            if (Boolean.FALSE.equals(canScrollFurther)) {
                break;
            }
        }
        visible(COMPONENTS);
    }

    public String componentsHeading() {
        return visible(COMPONENTS).getText();
    }
}
