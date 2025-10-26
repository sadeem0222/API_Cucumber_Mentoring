package stepdefinitions;

import com.github.javafaker.Faker;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.junit.Assert;
import pages.AllPages;
import utilities.Driver;

import static baseUrls.CLBaseUrl.spec;
import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static utilities.ObjectMapperUtils.getJsonNode;

public class E2EStepDefinitions {

    AllPages pages = new AllPages();
    static String firstname;
    static String lastname;
    static String email;
    static String token;
    static String contactId;


    @Given("user goes to url {string}")
    public void userGoesToUrl(String url) {
        Driver.getDriver().get(url);
    }

    @When("user signs in")
    public void userSignsIn() {
        pages.getSignInPage()
                .enterEmail(getJsonNode("credentials").get("email").asText())
                .enterPassword(getJsonNode("credentials").get("password").asText())
                .clickSubmit();
    }

    @When("user fills the form")
    public void userFillsTheForm() {
        firstname = getJsonNode("contact").get("firstName").asText();
        lastname = getJsonNode("contact").get("lastName").asText();
        email = getJsonNode("contact").get("email").asText();

        pages.getContactListPage()
                .clickAddContact()
                .enterFirstName(firstname)
                .enterLastName(lastname)
                .enterBirthDate(getJsonNode("contact").get("birthdate").asText())
                .enterEmail(email)
                .enterPhone(getJsonNode("contact").get("phone").asText())
                .enterStreet1(getJsonNode("contact").get("street1").asText())
                .enterStreet2(getJsonNode("contact").get("street2").asText())
                .enterCity(getJsonNode("contact").get("city").asText())
                .enterStateProvince(getJsonNode("contact").get("stateProvince").asText())
                .enterPostalCode(getJsonNode("contact").get("postalCode").asText())
                .enterCountry(getJsonNode("contact").get("country").asText())
                .clickSubmit();
    }

    @Then("asserts the added contact via API")
    public void assertsTheAddedContactViaAPI() {
        Response response = given(spec).get("/contacts");
        contactId = response.jsonPath().getString("find{it.email=='" + email + "'}._id");
        assertNotNull(contactId);
    }

    @And("close the browser")
    public void closeTheBrowser() {
        Driver.closeDriver();
    }


    @Given("user gets the token")
    public void userGetsTheToken() {
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}",
                getJsonNode("credentials").get("email").asText(),
                getJsonNode("credentials").get("password").asText());

        Response loginResponse = given(spec)
                .header("Content-Type", "application/json")
                .body(loginBody)
                .when()
                .post("/users/login");

        token = loginResponse.jsonPath().getString("token");

        Response getContacts = given(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/contacts");

        contactId = getContacts.jsonPath().getString("find{it.email=='" + email + "'}._id");
        assertNotNull("Contact ID not found", contactId);
    }

    @When("user updates the created contact via API")
    public void userUpdatesTheCreatedContactViaAPI() {
        String updatedName = "Updated_" + firstname;

        String updateBody = String.format("{\"firstName\": \"%s\"}", updatedName);

        Response response = given(spec)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(updateBody)
                .when()
                .patch("/contacts/" + contactId);

        response.then().statusCode(200);
        firstname = updatedName;
    }

    @Then("verify the contact updated successfully")
    public void verifyTheContactUpdatedSuccessfully() {
        Response verifyResponse = given(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/contacts/" + contactId);

        verifyResponse.then().statusCode(200);
        assertEquals(firstname, verifyResponse.jsonPath().getString("firstName"));
    }

    @When("user deletes the created contact via API")
    public void userDeletesTheCreatedContactViaAPI() {
        Response deleteResponse = given(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/contacts/" + contactId);

        deleteResponse.then().statusCode(200);
    }

    @Then("verify the contact deleted successfully")
    public void verifyTheContactDeletedSuccessfully() {
        Response response = given(spec)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/contacts/" + contactId);

        response.then().statusCode(404);
    }
}
