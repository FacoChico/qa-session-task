package qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public final class SearchPage extends MobilePage {
    private static final By SEARCH_INPUT = resource("search_src_text");
    private static final String RESULT_IN_LIST = "//*[@resource-id='org.wikipedia:id/fragment_search_results']"
            + "//*[@text='%s']";

    private final AndroidDriver driver;

    SearchPage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
    }

    public String inputHint() {
        return visible(SEARCH_INPUT).getText();
    }

    public boolean inputIsFocused() {
        return Boolean.parseBoolean(visible(SEARCH_INPUT).getDomAttribute("focused"));
    }

    public void searchFor(String query) {
        visible(SEARCH_INPUT).sendKeys(query);
    }

    public String resultTitle(String title) {
        return visible(result(title)).getText();
    }

    public ArticlePage openResult(String title) {
        click(result(title));
        return new ArticlePage(driver);
    }

    private static By result(String title) {
        return By.xpath(RESULT_IN_LIST.formatted(title));
    }
}
