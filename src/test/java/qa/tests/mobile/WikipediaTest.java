package qa.tests.mobile;

import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.net.URI;

import qa.pages.mobile.HomePage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public final class WikipediaTest {
    private static final String SELENIUM_ARTICLE = "Selenium (software)";
    private static final String SELENIUM_URL = "https://en.wikipedia.org/wiki/Selenium_%28software%29";

    private AndroidDriver driver;
    private HomePage home;

    @BeforeMethod
    private void startApp() {
        final var udid = System.getProperty("android.udid");
        if (udid == null || udid.isBlank()) {
            throw new IllegalArgumentException("Set -Dandroid.udid to the serial of the dedicated test device");
        }

        final var server = URI.create(System.getProperty("appium.url", "http://127.0.0.1:4723"));
        final var client = AppiumClientConfig.defaultConfig().baseUri(server);
        final var options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setUdid(udid)
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setNoReset(false)
                .setAutoGrantPermissions(true);

        driver = new AndroidDriver(client, options);
        home = new HomePage(driver);
        home.finishOnboarding();
    }

    @AfterMethod(alwaysRun = true)
    private void closeApp() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void shouldProvideSearchInputWhenAppOpens() {
        final var feedTab = home.feedTabLabel();

        final var search = home.openSearch();

        assertEquals(feedTab, "Community", "Home feed tab");
        assertEquals(search.inputHint(), "Search Wikipedia", "Search field hint");
        assertTrue(search.inputIsFocused(), "Search field should be ready for typing");
    }

    @Test
    public void shouldOpenMatchingArticleWhenSearchingForSelenium() {
        final var search = home.openSearch();

        search.searchFor("Selenium");
        assertEquals(search.resultTitle(SELENIUM_ARTICLE), SELENIUM_ARTICLE, "Search result");
        final var article = search.openResult(SELENIUM_ARTICLE);

        assertEquals(article.title(), SELENIUM_ARTICLE, "Opened article title");
    }

    @Test
    public void shouldRevealComponentsWhenArticleIsScrolled() {
        final var article = home.openArticleLink(SELENIUM_URL);
        assertEquals(article.title(), SELENIUM_ARTICLE, "Article opened from link");
        assertFalse(article.componentsAreVisible(), "Components should start below the fold");

        article.scrollToComponents();

        assertEquals(article.componentsHeading(), "Components", "Section revealed by scrolling");
    }
}
