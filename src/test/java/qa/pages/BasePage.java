package qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public abstract class BasePage {
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.getLong("ui.timeoutSeconds", 20)));
    }

    protected final WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    protected final void click(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }
}
