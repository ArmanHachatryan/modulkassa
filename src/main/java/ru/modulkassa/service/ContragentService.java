package ru.modulkassa.service;

import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class ContragentService {

	public static Response getCatalogContragent(User user, RetailPoint retailPoint, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.when()
				.queryParam("sortField", "name")
				.queryParam("sortDirection", "asc")
				.queryParam("count", 10)
				.get(BASE_URL + "/api/v1/retail-point/" + retailPoint.getId() + "/catalog/CONTRACTOR")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
