package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.util.Map;

public final class HomePage extends MobilePage {
    private static final By NAVIGATION = resource("main_nav_bar");
    private static final By ONBOARDING = text("All the world's knowledge");
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By SEARCH_TAB = By.xpath("//*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']");
    private static final By SEARCH_CARD = resource("search_card");
    private static final By SEARCH_WIDGET_PROMPT = text("A Faster way to Search");

    private final AndroidDriver driver;

    public HomePage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
    }

    public void finishOnboarding() {
        waitForEither(NAVIGATION, ONBOARDING);
        if (isVisible(ONBOARDING)) {
            click(FORWARD);
            visible(text("Data & Privacy"));
            click(FORWARD);
            visible(text("Read in more than 300 languages"));
            click(FORWARD);
            click(text("Skip"));
        }
        visible(NAVIGATION);
    }

    public String feedTabLabel() {
        return visible(text("Community")).getText();
    }

    public SearchPage openSearch() {
        click(SEARCH_TAB);
        dismissPopupBefore(SEARCH_CARD, SEARCH_WIDGET_PROMPT);
        click(SEARCH_CARD);
        return new SearchPage(driver);
    }

    public ArticlePage openArticleLink(String url) {
        driver.executeScript("mobile: deepLink", Map.of("url", url, "package", "org.wikipedia"));
        return new ArticlePage(driver);
    }
}
