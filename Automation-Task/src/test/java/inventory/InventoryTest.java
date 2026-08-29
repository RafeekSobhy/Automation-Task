package inventory;

import base.BaseTest;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import utils.DataDriven;

import java.io.IOException;

public class InventoryTest extends BaseTest {

    private static final String TEST_DATA_PATH = "testData/testData.json";

    @Test(description = "Verify inventory page elements after a successful login")
    public void testInventoryPageElements() throws IOException {
        JSONObject data = DataDriven.jsonReader(TEST_DATA_PATH);
        JSONObject validUser = data.getJSONObject("validUser");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(validUser.getString("username"), validUser.getString("password"));

        InventoryPage inventoryPage = new InventoryPage(driver);

        Assert.assertEquals(driver.getTitle(), "Swag Labs", "Page title mismatch");
        Assert.assertTrue(inventoryPage.isCartIconDisplayed(), "Cart icon is not displayed");
        Assert.assertEquals(inventoryPage.getInventoryItemCount(), 6, "Expected 6 products on inventory page");
    }
}
