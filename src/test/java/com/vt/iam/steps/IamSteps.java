package com.vt.iam.steps;

import com.vt.iam.app.DemoIamServer;
import com.vt.iam.hooks.Hooks;
import com.vt.iam.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import static io.restassured.RestAssured.given;

public class IamSteps {
    private LoginPage loginPage;
    private String apiCookie;
    private Response apiResponse;

    private WebDriver driver() {
        Assert.assertNotNull(Hooks.driver, "Browser was not started. Check that the scenario has @ui.");
        return Hooks.driver;
    }

    @Given("I open the IAM login page")
    public void openLoginPage() {
        loginPage = new LoginPage(driver());
        loginPage.open(DemoIamServer.BASE_URL);
    }

    @When("I sign in with username {string} and password {string}")
    public void signIn(String username, String password) {
        loginPage.login(username, password);
    }

    @Then("I should see the {string}")
    public void verifyDashboard(String expectedTitle) {
        Assert.assertEquals(loginPage.dashboardTitle(), expectedTitle);
    }

    @When("I open the administrator page directly")
    public void openAdminPageDirectly() {
        loginPage.openAdminPage(DemoIamServer.BASE_URL);
    }

    @Then("I should see an access denied message")
    public void verifyAccessDenied() {
        Assert.assertEquals(loginPage.accessDeniedMessage(), "Access Denied");
    }

    @Then("I should see an invalid credentials message")
    public void verifyInvalidCredentials() {
        Assert.assertEquals(loginPage.loginError(), "Invalid username or password");
    }

    @Given("I authenticate to the IAM API as {string} with password {string}")
    public void authenticateToApi(String username, String password) {
        Response loginResponse = given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("username", username)
                .formParam("password", password)
                .post(DemoIamServer.BASE_URL + "/api/login");

        Assert.assertEquals(loginResponse.statusCode(), 200,
                "API login should succeed for the supplied demo account.");
        apiCookie = loginResponse.getCookie("IAMSESSION");
        Assert.assertNotNull(apiCookie, "Login response should provide a session cookie.");
    }

    @When("I request the administrator API")
    public void requestAdministratorApi() {
        apiResponse = given()
                .cookie("IAMSESSION", apiCookie)
                .get(DemoIamServer.BASE_URL + "/api/admin");
    }

    @Then("the API response status should be {int}")
    public void verifyApiStatus(int expectedStatus) {
        Assert.assertEquals(apiResponse.statusCode(), expectedStatus);
    }

    @Then("the API response message should be {string}")
    public void verifyApiMessage(String expectedMessage) {
        Assert.assertEquals(apiResponse.jsonPath().getString("message"), expectedMessage);
    }
}
