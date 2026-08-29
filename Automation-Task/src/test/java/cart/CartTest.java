package cart;

import base.BaseTest;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;
import utils.DataDriven;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CartTest extends BaseTest {

    private static final String TEST_DATA_PATH = "testData/testData.json";

    private LoginPage loginPage;
    private InventoryPage inventoryPage;
    private JSONObject testData;
    private List<String> cartProducts;

    @BeforeMethod
    public void loginBeforeEachTest() throws IOException {
        testData = DataDriven.jsonReader(TEST_DATA_PATH);
        JSONObject validUser = testData.getJSONObject("validUser");

        loginPage = new LoginPage(driver);
        loginPage.login(validUser.getString("username"), validUser.getString("password"));
        inventoryPage = new InventoryPage(driver);

        cartProducts = new ArrayList<>();
        JSONArray products = testData.getJSONArray("cartProducts");
        for (int i = 0; i < products.length(); i++) {
            cartProducts.add(products.getString(i));
        }
    }

    @Test(description = "Verify LinkedIn, Facebook and X social links open the correct sites")
    public void testSocialLinks() {
        Assert.assertTrue(inventoryPage.getLinkedInUrl().contains("linkedin"),
                "LinkedIn link did not open a linkedin URL");
        Assert.assertTrue(inventoryPage.getFacebookUrl().contains("facebook"),
                "Facebook link did not open a facebook URL");
        Assert.assertTrue(inventoryPage.getTwitterUrl().contains("x.com"),
                "X (Twitter) link did not open an x.com URL");
    }

    @Test(description = "Verify the cart is empty by default after login")
    public void testCartIsEmpty() {
        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);

        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Cart should be empty on a fresh login");
    }

    @Test(description = "Add 3 products from JSON and verify they appear in the cart, in order")
    public void testAddThreeProductsFromJson() {
        for (String product : cartProducts) {
            inventoryPage.addProductToCart(product);
        }

        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);

        Assert.assertEquals(cartPage.getCartItemNames(), cartProducts,
                "Cart items do not match the expected products, or are in the wrong order");
    }

    @Test(description = "Remove one product from the cart and verify button states on inventory page")
    public void testRemoveOneProduct() {
        for (String product : cartProducts) {
            inventoryPage.addProductToCart(product);
        }

        String productToRemove = cartProducts.get(1);

        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);
        cartPage.removeProduct(productToRemove);
        cartPage.continueShopping();

        Assert.assertEquals(inventoryPage.getProductButtonText(productToRemove), "Add to cart",
                "Removed product's button should read 'Add to cart'");

        for (String product : cartProducts) {
            if (!product.equals(productToRemove)) {
                Assert.assertEquals(inventoryPage.getProductButtonText(product), "Remove",
                        product + " should still show 'Remove'");
            }
        }
    }

    @Test(description = "Verify the checkout Item Total matches the sum of individual product prices")
    public void testCartTotalPriceMatchesCheckout() {
        double expectedTotal = 0.0;
        for (String product : cartProducts) {
            expectedTotal += inventoryPage.getProductPrice(product);
            inventoryPage.addProductToCart(product);
        }

        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillInfo("Test", "User", "12345");
        checkoutPage.clickContinue();

        double actualTotal = checkoutPage.getItemTotal();

        Assert.assertEquals(actualTotal, expectedTotal, 0.01,
                "Sum of individual product prices does not match the checkout Item Total");
    }

    // ASSUMPTION: saucedemo.com does not block checkout with an empty cart - verify manually,
    // and update this assertion if the real behavior differs.
    @Test(description = "Verify behavior when proceeding to checkout with an empty cart")
    public void testCheckoutWithEmptyCart() {
        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Cart should be empty at the start of this test");

        cartPage.clickCheckout();

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout-step-one.html"),
                "Expected to reach the checkout form even with an empty cart (no blocking behavior observed)");
    }

    // ASSUMPTION: cart contents persist through logout/login on saucedemo.com - verify manually,
    // and flip this assertion if the real behavior differs.
    @Test(description = "Verify cart state after logging out and logging back in")
    public void testCartStateAfterLogoutLogin() throws IOException {
        inventoryPage.addProductToCart(cartProducts.get(0));
        inventoryPage.addProductToCart(cartProducts.get(1));

        inventoryPage.logout();

        JSONObject validUser = testData.getJSONObject("validUser");
        loginPage = new LoginPage(driver);
        loginPage.login(validUser.getString("username"), validUser.getString("password"));
        inventoryPage = new InventoryPage(driver);

        inventoryPage.clickCartIcon();
        CartPage cartPage = new CartPage(driver);

        Assert.assertEquals(cartPage.getCartItemCount(), 2,
                "Expected the 2 previously added items to still be in the cart after logout/login");
    }
}
