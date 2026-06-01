package stepdefinitions.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import models.OrderRequest;
import org.junit.Assert;
import utils.ApiClient;

import java.io.IOException;
import java.util.Map;

/**
 * Cucumber step definitions for the Beeceptor GET and POST API tests.
 */
public class ApiStepDefinitions {

    private static final String EXPECTED_PATH = "/sample-request?author=beeceptor";
    private static final String EXPECTED_HOST = "echo.free.beeceptor.com";
    private static final String EXPECTED_USER_AGENT = "LabcorpAutomation-API-Test/1.0";
    private static final String EXPECTED_ACCEPT = "application/json";
    private static final String EXPECTED_CONTENT_TYPE = "application/json";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Response response;
    private JsonNode responseJson;
    private OrderRequest requestPayload;

    /**
     * Prepares the sample order payload for the POST scenario.
     */
    @Given("I prepare the sample order payload")
    public void iPrepareTheSampleOrderPayload() {
        requestPayload = OrderRequest.sampleOrder();
        printPass("Sample POST payload prepared");
    }

    /**
     * Sends the GET request to the Beeceptor endpoint.
     */
    @When("I send a GET request to the echo endpoint")
    public void iSendAGetRequestToTheEchoEndpoint() throws IOException {
        response = ApiClient.getSampleRequest();
        responseJson = readResponse(response);
        printPass("GET request sent");
    }

    /**
     * Sends the POST request to the Beeceptor endpoint.
     */
    @When("I send a POST request to the echo endpoint")
    public void iSendAPostRequestToTheEchoEndpoint() throws IOException {
        response = ApiClient.postSampleRequest(requestPayload);
        responseJson = readResponse(response);
        printPass("POST request sent");
    }

    /**
     * Verifies that the API returned HTTP 200.
     *
     * @param expectedStatusCode expected HTTP status code
     */
    @Then("the status code should be {int}")
    public void theStatusCodeShouldBe(int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        assertEquals("HTTP Status Code", actualStatusCode, expectedStatusCode);
    }

    /**
     * Validates the GET response path field.
     */
    @Then("the path field should be correct")
    public void thePathFieldShouldBeCorrect() {
        String actualPath = responseJson.path("path").asText("");
        assertEquals("path field", actualPath, EXPECTED_PATH);
    }

    /**
     * Validates the GET response ip field.
     */
    @Then("the ip field should be present")
    public void theIpFieldShouldBePresent() {
        String actualIp = responseJson.path("ip").asText("");
        if (actualIp.isBlank() || !actualIp.contains(":")) {
            fail("ip field", "Expected a non-empty ip value, but found: " + actualIp);
        }

        printPass("ip field = " + actualIp);
    }

    /**
     * Validates the GET response headers.
     */
    @Then("the headers should be validated")
    public void theHeadersShouldBeValidated() {
        JsonNode headersNode = responseJson.path("headers");
        Map<String, String> headers = objectMapper.convertValue(headersNode, new TypeReference<>() {
        });

        assertHeader(headers, "Host", EXPECTED_HOST);
        assertHeader(headers, "User-Agent", EXPECTED_USER_AGENT);
        assertHeaderContains(headers, "Accept", EXPECTED_ACCEPT);
        assertHeader(headers, "Content-Type", EXPECTED_CONTENT_TYPE);
        assertHeader(headers, "X-Test-Client", "LabcorpAutomation");

        headers.forEach((name, value) -> printPass("Header " + name + " = " + value));
    }

    /**
     * Validates the POST response customer fields.
     */
    @Then("the customer details should be correct")
    public void theCustomerDetailsShouldBeCorrect() {
        JsonNode payload = getPayloadNode();
        assertEquals("customer.name", payload.path("customer").path("name").asText(""), requestPayload.customer().name());
        assertEquals("customer.email", payload.path("customer").path("email").asText(""), requestPayload.customer().email());
        assertEquals("customer.phone", payload.path("customer").path("phone").asText(""), requestPayload.customer().phone());
    }

    /**
     * Validates the POST response address fields.
     */
    @Then("the address details should be correct")
    public void theAddressDetailsShouldBeCorrect() {
        JsonNode address = getPayloadNode().path("customer").path("address");
        assertEquals("address.street", address.path("street").asText(""), requestPayload.customer().address().street());
        assertEquals("address.city", address.path("city").asText(""), requestPayload.customer().address().city());
        assertEquals("address.state", address.path("state").asText(""), requestPayload.customer().address().state());
        assertEquals("address.zipcode", address.path("zipcode").asText(""), requestPayload.customer().address().zipcode());
        assertEquals("address.country", address.path("country").asText(""), requestPayload.customer().address().country());
    }

    /**
     * Validates the POST response first and second item fields.
     */
    @Then("the item details should be correct")
    public void theItemDetailsShouldBeCorrect() {
        JsonNode items = getPayloadNode().path("items");

        assertItem(items.get(0), requestPayload.items().get(0), 1);
        assertItem(items.get(1), requestPayload.items().get(1), 2);
    }

    /**
     * Validates the POST response payment fields.
     */
    @Then("the payment details should be correct")
    public void thePaymentDetailsShouldBeCorrect() {
        JsonNode payment = getPayloadNode().path("payment");
        assertEquals("payment.method", payment.path("method").asText(""), requestPayload.payment().method());
        assertEquals("payment.transaction_id", payment.path("transaction_id").asText(""), requestPayload.payment().transactionId());
        assertEquals("payment.amount", payment.path("amount").asText(""), requestPayload.payment().amount().toPlainString());
        assertEquals("payment.currency", payment.path("currency").asText(""), requestPayload.payment().currency());
    }

    /**
     * Validates the POST response shipping fields.
     */
    @Then("the shipping details should be correct")
    public void theShippingDetailsShouldBeCorrect() {
        JsonNode shipping = getPayloadNode().path("shipping");
        assertEquals("shipping.method", shipping.path("method").asText(""), requestPayload.shipping().method());
        assertEquals("shipping.cost", shipping.path("cost").asText(""), requestPayload.shipping().cost().toPlainString());
        assertEquals("shipping.estimated_delivery", shipping.path("estimated_delivery").asText(""), requestPayload.shipping().estimatedDelivery());
    }

    /**
     * Validates the POST response order status and created date fields.
     */
    @Then("the order metadata should be correct")
    public void theOrderMetadataShouldBeCorrect() {
        JsonNode payload = getPayloadNode();
        assertEquals("order_status", payload.path("order_status").asText(""), requestPayload.orderStatus());
        assertEquals("created_at", payload.path("created_at").asText(""), requestPayload.createdAt());
    }

    /**
     * Reads the raw API response into a JsonNode.
     *
     * @param apiResponse REST Assured response
     * @return parsed JSON response
     * @throws IOException when response parsing fails
     */
    private JsonNode readResponse(Response apiResponse) throws IOException {
        return objectMapper.readTree(apiResponse.asString());
    }

    /**
     * Returns the payload node whether the response echoes the request body directly
     * or nests it under a wrapper field.
     *
     * @return payload node
     */
    private JsonNode getPayloadNode() {
        JsonNode parsedBodyNode = responseJson.path("parsedBody");
        if (!parsedBodyNode.isMissingNode() && !parsedBodyNode.isNull()) {
            return parsedBodyNode;
        }

        JsonNode bodyNode = responseJson.path("body");
        if (!bodyNode.isMissingNode() && !bodyNode.isNull()) {
            if (bodyNode.isObject()) {
                return bodyNode;
            }
            if (bodyNode.isTextual() && isJson(bodyNode.asText())) {
                try {
                    return objectMapper.readTree(bodyNode.asText());
                } catch (IOException ex) {
                    fail("POST payload", "Unable to parse nested body JSON: " + ex.getMessage());
                }
            }
        }

        JsonNode jsonNode = responseJson.path("json");
        if (!jsonNode.isMissingNode() && !jsonNode.isNull()) {
            if (jsonNode.isObject()) {
                return jsonNode;
            }
            if (jsonNode.isTextual() && isJson(jsonNode.asText())) {
                try {
                    return objectMapper.readTree(jsonNode.asText());
                } catch (IOException ex) {
                    fail("POST payload", "Unable to parse nested json field: " + ex.getMessage());
                }
            }
        }

        return responseJson;
    }

    /**
     * Validates an item entry in the POST payload.
     *
     * @param actualItem JSON node from the response
     * @param expectedItem expected item model
     * @param index item index for logging
     */
    private void assertItem(JsonNode actualItem, OrderRequest.Item expectedItem, int index) {
        assertEquals("items[" + index + "].product_id", actualItem.path("product_id").asText(""), expectedItem.productId());
        assertEquals("items[" + index + "].name", actualItem.path("name").asText(""), expectedItem.name());
        assertEquals("items[" + index + "].quantity", actualItem.path("quantity").asText(""), String.valueOf(expectedItem.quantity()));
        assertEquals("items[" + index + "].price", actualItem.path("price").asText(""), expectedItem.price().toPlainString());
    }

    /**
     * Validates a header value and prints the result.
     *
     * @param headers actual headers
     * @param headerName header name
     * @param expectedValue expected header value
     */
    private void assertHeader(Map<String, String> headers, String headerName, String expectedValue) {
        String actualValue = headers.get(headerName);
        assertEquals("header[" + headerName + "]", actualValue, expectedValue);
    }

    /**
     * Validates that a header contains the expected text.
     *
     * @param headers actual headers
     * @param headerName header name
     * @param expectedFragment expected text fragment
     */
    private void assertHeaderContains(Map<String, String> headers, String headerName, String expectedFragment) {
        String actualValue = headers.get(headerName);
        if (actualValue != null && actualValue.contains(expectedFragment)) {
            printPass("header[" + headerName + "] contains " + expectedFragment + " = " + actualValue);
            return;
        }

        fail("header[" + headerName + "]", "Expected value containing [" + expectedFragment + "] but found [" + actualValue + "]");
    }

    /**
     * Asserts equality with a clear console message.
     *
     * @param label field name
     * @param actual actual value
     * @param expected expected value
     */
    private void assertEquals(String label, String actual, String expected) {
        if (expected != null && expected.equals(actual)) {
            printPass(label + " = " + actual);
            return;
        }

        fail(label, "Expected [" + expected + "] but found [" + actual + "]");
    }

    /**
     * Asserts integer equality with a clear console message.
     *
     * @param label field name
     * @param actual actual value
     * @param expected expected value
     */
    private void assertEquals(String label, int actual, int expected) {
        if (actual == expected) {
            printPass(label + " = " + actual);
            return;
        }

        fail(label, "Expected [" + expected + "] but found [" + actual + "]");
    }

    /**
     * Writes a pass message to the console.
     *
     * @param message pass message
     */
    private void printPass(String message) {
        System.out.println("[PASS] " + message);
    }

    /**
     * Fails the test with a clear console message.
     *
     * @param label field or validation name
     * @param message failure detail
     */
    private void fail(String label, String message) {
        String failureMessage = label + " failed: " + message;
        System.out.println("[FAIL] " + failureMessage);
        Assert.fail(failureMessage);
    }

    /**
     * Checks whether a string looks like JSON.
     *
     * @param value string value
     * @return true when the string appears to be JSON
     */
    private boolean isJson(String value) {
        String trimmed = value == null ? "" : value.trim();
        return (trimmed.startsWith("{") && trimmed.endsWith("}"))
                || (trimmed.startsWith("[") && trimmed.endsWith("]"));
    }
}
