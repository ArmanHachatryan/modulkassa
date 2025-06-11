package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.user.Tariff;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class UserService {

	public static Response deleteUser(User user, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.when()
				.delete(BASE_URL + "/api/v1/user")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response registerUser(User body, HttpStatus status) {
		return given()
				.contentType(ContentType.JSON)
				.when()
				.body(body)
				.post(BASE_URL + "/api/v1/web-user")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response changeUserTariff(Tariff tariff, User user,
											User admin, HttpStatus status) {
		return given()
				.auth().basic(admin.getEmail(), admin.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.body(tariff)
				.post(BASE_URL + "/api/v2/admin/user/" + user.getEmail() + "/feature-set")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
