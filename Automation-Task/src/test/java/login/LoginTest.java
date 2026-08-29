package login;

import base.BaseTest;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.DataDriven;

import java.io.IOException;

public class LoginTest extends BaseTest {

    private static final String TEST_DATA_PATH = "testData/testData.json";

    @Test(description = "Verify successful login redirects the user to the inventory page")
    public void testSuccessfulLogin() throws IOException {
        JSONObject data = DataDriven.jsonReader(TEST_DATA_PATH);
        JSONObject validUser = data.getJSONObject("validUser");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(validUser.getString("username"), validUser.getString("password"));

        Assert.assertTrue(driver.getCurrentUrl().contains("/inventory.html"),
                "User was not redirected to the inventory page after a valid login");
    }

    @Test(description = "Verify login fails with invalid username/password")
    public void testInvalidLogin() throws IOException {
        JSONObject data = DataDriven.jsonReader(TEST_DATA_PATH);
        JSONObject invalidUser = data.getJSONObject("invalidUser");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(invalidUser.getString("username"), invalidUser.getString("password"));

        Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"),
                "Expected 'Username and password do not match' error was not displayed");
    }

    @Test(description = "Verify login fails when the password field is left empty")
    public void testLoginWithoutPassword() throws IOException {
        JSONObject data = DataDriven.jsonReader(TEST_DATA_PATH);
        JSONObject validUser = data.getJSONObject("validUser");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.enterUsername(validUser.getString("username"));
        loginPage.clickLogin();

        Assert.assertTrue(loginPage.getErrorMessage().contains("Password is required"),
                "Expected 'Password is required' error was not displayed");
    }
}
