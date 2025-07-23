package ru.modulkassa.apiService;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.State;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class IShopDocumentService {

	public static Response getIShopDocuments(User user, RetailPoint retailPoint, int start, int count, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.queryParam("start", start)
				.queryParam("count", count)
				.queryParam("q")
				.queryParam("sortField", "checkoutDateTime")
				.queryParam("sortDirection", "desc")
				.get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs")
				.then()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getIShopDocuments(User user, RetailPoint retailPoint, int start, int count,
											 State filter, HttpStatus status) {

		String q = String.format("currentState=in=(%s)", filter);

		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.queryParam("start", start)
				.queryParam("count", count)
				.queryParam("q", q)
				.queryParam("sortField", "checkoutDateTime")
				.queryParam("sortDirection", "desc")
				.get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs")
				.then()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getIShopDocumentByDocumentId(User user, RetailPoint retailPoint, String documentId, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.when()
				.get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs/" + documentId)
				.then()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getIShopDocumentStatusByRemoteId(String userName, String password, String remoteId, HttpStatus status) {
		return given()
				.auth().basic(userName, password)
				.when()
				.get(BASE_URL + "/api/fn/v1/doc/" + remoteId + "/status")
				.then()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response changeIShopDocumentState(User admin, RetailPoint retailPoint,
													String remoteId, State state, HttpStatus status) {
		return given()
				.auth().basic(admin.getEmail(), admin.getPassword())
				.when()
				.post(BASE_URL + "/api/fn/v1/admin/retail-point/" + retailPoint.getId()
						+ "/document/" + remoteId + "/status/" + state.name())
				.then()
				.statusCode(status.getCode())
				.extract().response();
	}
}
