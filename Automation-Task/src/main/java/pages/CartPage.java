package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class CartPage {

    private final WebDriver driver;

    private final By cartItems = By.className("cart_item");
    private final By cartItemNames = By.className("inventory_item_name");
    private final By checkoutButton = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    public List<String> getCartItemNames() {
        List<String> names = new ArrayList<>();
        for (WebElement el : driver.findElements(cartItemNames)) {
            names.add(el.getText());
        }
        return names;
    }

    public void removeProduct(String productName) {
        WebElement item = driver.findElement(By.xpath(
                "//div[(@class='inventory_item_name' or @data-test='inventory-item-name')" +
                        " and normalize-space(text())='" + productName + "']" +
                        "/ancestor::div[@class='cart_item']"));
        item.findElement(By.cssSelector("button")).click();
    }

    public void clickCheckout() {
        driver.findElement(checkoutButton).click();
    }

    public void continueShopping() {
        driver.findElement(continueShoppingButton).click();
    }
}
