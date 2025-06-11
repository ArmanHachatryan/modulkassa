package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class RetailPointService {
	public static Response createRetailPoint(User user, RetailPointType retailPointType,
											 RetailPoint retailPoint, HttpStatus status) {
		String type = retailPointType.name();
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.body(retailPoint)
				.post(BASE_URL + "/api/v1/retail-points?type=" + type)
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response activateRetailPoint(User user,
											   Integer posLinkToken, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.post(BASE_URL + "/api/v1/pos-user?posLinkToken=" + posLinkToken)
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
