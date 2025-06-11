package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.atol.AtolCredentialRequest;
import ru.modulkassa.dto.atol.AtolDocument;
import ru.modulkassa.dto.atol.AtolTokenCreateResponse;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.fixture.AtolDocumentFixture;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class AtolService {

	public static Response getAtolV5Token(User user, HttpStatus status) {
		AtolCredentialRequest atolCredentialRequest = AtolDocumentFixture.getAtolCreds(user);

		return given()
				.contentType(ContentType.JSON)
				.when()
				.body(atolCredentialRequest)
				.post(BASE_URL + "/api/fn/possystem/v5/getToken")
				.then()
				.log()
				.ifValidationFails()
				.statusCode(status.getCode())
				.extract()
				.response();
	}

	public static Response createAtolV5Document(AtolTokenCreateResponse atolTokenCreateResponse, RetailPoint retailPoint,
												String docType, AtolDocument atolDocument, HttpStatus status) {

		return given()
				.contentType(ContentType.JSON)
				.when()
				.body(atolDocument)
				.queryParam("token", atolTokenCreateResponse.getToken())
				.post(BASE_URL + "/api/fn/possystem/v5/" + retailPoint.getId() + "/" + docType)
				.then()
				.log()
				.ifValidationFails()
				.statusCode(status.getCode())
				.extract()
				.response();
	}

	public static Response getAtolV5DocumentReport(RetailPoint retailPoint, String remoteId,
												   AtolTokenCreateResponse atolTokenCreateResponse, HttpStatus status) {

		return given()
				.contentType(ContentType.JSON)
				.when()
				.queryParam("token", atolTokenCreateResponse.getToken())
				.get(BASE_URL + "/api/fn/possystem/v5/" + retailPoint.getId() + "/report/" + remoteId)
				.then()
				.log()
				.ifValidationFails()
				.statusCode(status.getCode())
				.extract()
				.response();
	}
}
