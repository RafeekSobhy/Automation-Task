package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class InventoryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cartIcon = By.className("shopping_cart_link");
    private final By inventoryItems = By.className("inventory_item");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");
    private final By linkedInIcon = By.cssSelector(".social_linkedin a");
    private final By facebookIcon = By.cssSelector(".social_facebook a");
    private final By twitterIcon = By.cssSelector(".social_twitter a");

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isCartIconDisplayed() {
        return driver.findElement(cartIcon).isDisplayed();
    }

    public int getInventoryItemCount() {
        return driver.findElements(inventoryItems).size();
    }

    public void clickCartIcon() {
        driver.findElement(cartIcon).click();
    }

    private WebElement getProductElement(String productName) {
        return driver.findElement(By.xpath(
                "//div[(@class='inventory_item_name' or @data-test='inventory-item-name')" +
                        " and normalize-space(text())='" + productName + "']" +
                        "/ancestor::div[@class='inventory_item']"));
    }

    public void addProductToCart(String productName) {
        getProductElement(productName).findElement(By.cssSelector("button")).click();
    }

    public String getProductButtonText(String productName) {
        return getProductElement(productName).findElement(By.cssSelector("button")).getText();
    }

    public double getProductPrice(String productName) {
        String priceText = getProductElement(productName)
                .findElement(By.className("inventory_item_price"))
                .getText();
        return Double.parseDouble(priceText.replace("$", "").trim());
    }

    public void logout() {
        driver.findElement(menuButton).click();
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink));
        driver.findElement(logoutLink).click();
    }

    private String clickSocialIconAndGetUrl(By icon) {
        String originalWindow = driver.getWindowHandle();
        driver.findElement(icon).click();

        wait.until(d -> d.getWindowHandles().size() > 1);

        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        String url = driver.getCurrentUrl();
        driver.close();
        driver.switchTo().window(originalWindow);
        return url;
    }

    public String getLinkedInUrl() {
        return clickSocialIconAndGetUrl(linkedInIcon);
    }

    public String getFacebookUrl() {
        return clickSocialIconAndGetUrl(facebookIcon);
    }

    public String getTwitterUrl() {
        return clickSocialIconAndGetUrl(twitterIcon);
    }
}
