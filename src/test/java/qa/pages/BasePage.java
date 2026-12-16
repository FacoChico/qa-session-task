package qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public abstract class BasePage {
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.getLong("ui.timeoutSeconds", 20)));
    }

    protected final <T> T until(ExpectedCondition<T> condition) {
        return wait.until(condition);
    }

    protected final WebElement visible(By locator) {
        return until(visibilityOfElementLocated(locator));
    }

    protected final void click(By locator) {
        until(elementToBeClickable(locator)).click();
    }
}
