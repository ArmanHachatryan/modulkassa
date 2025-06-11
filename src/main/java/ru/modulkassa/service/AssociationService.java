package ru.modulkassa.service;

import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class AssociationService {

	public static Response createAssociate(User user, String retailPointId, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.when()
				.post(BASE_URL + "/api/fn/v1/associate/" + retailPointId)
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
