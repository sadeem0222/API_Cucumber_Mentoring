package stepdefinitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.cienvironment.internal.com.eclipsesource.json.Json;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import utilities.ObjectMapperUtils;

import java.io.File;
import java.util.regex.Matcher;

import static baseUrls.CLBaseUrl.spec;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.Matchers.*;
import static utilities.ObjectMapperUtils.getJsonNode;

public class CLStepDefs {

    Response response;
    JsonNode payload;
    static String contactId;

    @Given("prepare the payload named {string}")
    public void prepareThePayloadNamed(String fileName) {
        payload = getJsonNode(fileName);
        System.out.println(payload.toPrettyString());
    }

    @When("send the post request to add contact")
    public void sendThePostRequestToAddContact() {
        //https://thinking-tester-contact-list.herokuapp.com/contacts
        response = given(spec).body(payload).post("/contacts");
        response.prettyPrint();
    }

    @Then("status code should be {int}")
    public void statusCodeShouldBe(int statusCode) {
        response.then().statusCode(statusCode).time(lessThan(3000L));
    }

    @And("response body should contain corresponding fields")
    public void responseBodyShouldContainCorrespondingFields() {

        response
                .then()
                .body(
                        "firstName", equalTo(payload.get("firstName").asText()),
                        "lastName", equalTo(payload.get("lastName").asText()),
                        "birthdate", equalTo(payload.get("birthdate").asText()),
                        "email", equalTo(payload.get("email").asText()),
                        "phone", equalTo(payload.get("phone").asText()),
                        "street1", equalTo(payload.get("street1").asText()),
                        "street2", equalTo(payload.get("street2").asText()),
                        "city", equalTo(payload.get("city").asText()),
                        "stateProvince", equalTo(payload.get("stateProvince").asText()),
                        "postalCode", equalTo(payload.get("postalCode").asText()),
                        "country", equalTo(payload.get("country").asText())
                );
        contactId = response.jsonPath().get("_id");
    }

    @When("send the delete request to delete contact")
    public void send_the_delete_request_to_delete_contact() {
        //https://thinking-tester-contact-list.herokuapp.com/contacts/
        response = given(spec).delete("/contacts/" + contactId);
        response.prettyPrint();
    }

    @Then("response body should contain {string}")
    public void response_body_should_contain(String string) {
        response.then().body(containsString(string));
    }

    @When("send the get request to get contact")
    public void sendTheGetRequestToGetContact() {
        response = given(spec).get("/contacts/" + contactId);
    }

    @And("response body should be empty")
    public void responseBodyShouldBeEmpty() {
        response.then().body(emptyString());
    }
}
