package utils;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.OrderRequest;

/**
 * Small REST Assured client for the Beeceptor sample endpoints.
 */
public final class ApiClient {

    private static final String GET_URL = "http://echo.free.beeceptor.com/sample-request?author=beeceptor";
    private static final String POST_URL = "http://echo.free.beeceptor.com/sample-request?author=beeceptor";

    static {
        RestAssured.useRelaxedHTTPSValidation();
    }

    private ApiClient() {
        // Utility class.
    }

    /**
     * Sends the GET request used by the first test.
     *
     * @return API response
     */
    public static Response getSampleRequest() {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .header("Host", "echo.free.beeceptor.com")
                .header("User-Agent", "LabcorpAutomation-API-Test/1.0")
                .header("X-Test-Client", "LabcorpAutomation")
                .when()
                .get(GET_URL)
                .then()
                .extract()
                .response();
    }

    /**
     * Sends the POST request used by the second test.
     *
     * @param request payload to submit
     * @return API response
     */
    public static Response postSampleRequest(OrderRequest request) {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(POST_URL)
                .then()
                .extract()
                .response();
    }
}
