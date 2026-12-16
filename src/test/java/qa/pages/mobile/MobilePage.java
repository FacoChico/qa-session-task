package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import qa.pages.BasePage;

import static org.openqa.selenium.support.ui.ExpectedConditions.or;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

abstract class MobilePage extends BasePage {
    private static final By CLOSE = AppiumBy.accessibilityId("Close");

    private final AndroidDriver driver;

    MobilePage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
    }

    static By resource(String name) {
        return By.id("org.wikipedia:id/" + name);
    }

    static By text(String label) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + label + "\")");
    }

    final void waitForEither(By first, By second) {
        until(or(visibilityOfElementLocated(first), visibilityOfElementLocated(second)));
    }

    final boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    final void dismissPopupBefore(By destination, By popup) {
        waitForEither(destination, popup);
        if (isVisible(popup)) {
            click(CLOSE);
        }
        visible(destination);
    }
}
