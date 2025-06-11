package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.kkm.KKMInfo;
import ru.modulkassa.dto.kkm.PosUser;
import ru.modulkassa.dto.retailPoint.PosLinkToken;
import ru.modulkassa.dto.user.User;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class KkmService {

	public static Response connectRetailPointToKKM(String retailPointId,
												   PosUser posUser, KKMInfo KKMInfo,
												   HttpStatus status) {
		return given()
				.auth().basic(posUser.getEmail(), posUser.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.body(KKMInfo)
				.put(BASE_URL + "/api/v1/retail-point/" + retailPointId + "/kkm")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getKKMSlotId(User admin, String url, String fn, HttpStatus status) {
		return given()
				.auth().basic(admin.getEmail(), admin.getPassword())
				.when()
				.queryParam("url", url)
				.queryParam("fn", fn)
				.get(BASE_URL + "/api/v1/bfr-server/slot/")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response getListBlockedSlotId(User admin, HttpStatus status) {
		return given()
				.auth().basic(admin.getEmail(), admin.getPassword())
				.when()
				.get(BASE_URL + "/api/v1/bfr-server/blocked-slots")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response unblockSlotId(User admin, String slotId, HttpStatus status) {
		return given()
				.auth().basic(admin.getEmail(), admin.getPassword())
				.when()
				.put(BASE_URL + "/api/v1/bfr-server/slot/" + slotId + "/unblock")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}

	public static Response createPosLinkToken(User user, String retailPointId,
											  PosLinkToken posLinkToken, HttpStatus status) {
		return given()
				.auth().basic(user.getEmail(), user.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.body(posLinkToken)
				.put(BASE_URL + "/api/v1/retail-point/" + retailPointId)
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
