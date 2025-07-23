package ru.modulkassa.apiService;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.common.constants.HttpStatus;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class V2DocService {
	public static Response createIShopDocumentByV2Doc(Association association,
													  IShopDocumentRequest IShopDocumentRequest,
													  HttpStatus status) {
		return given()
				.auth().basic(association.getUserName(), association.getPassword())
				.contentType(ContentType.JSON)
				.when()
				.body(IShopDocumentRequest)
				.post(BASE_URL + "/api/fn/v2/doc")
				.then()
				.log().ifValidationFails()
				.statusCode(status.getCode())
				.extract().response();
	}
}
