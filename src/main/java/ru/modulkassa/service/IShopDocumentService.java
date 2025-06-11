package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class IShopDocumentService {

	public static Response getIShopDocuments(User user, RetailPoint retailPoint, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.queryParam("start", 0)
				.queryParam("count", 50)
				.queryParam("q")
				.queryParam("sortField", "checkoutDateTime")
				.queryParam("sortDirection", "desc")
				.get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getIShopDocumntById(User user, RetailPoint retailPoint, String documentId, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.when()
				.get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs/" + documentId)
				.then()
				.log().ifValidationFails()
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
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
