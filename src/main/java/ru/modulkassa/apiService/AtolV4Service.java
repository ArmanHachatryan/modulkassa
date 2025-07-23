package ru.modulkassa.apiService;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.apiDto.atol.AtolCredentialRequest;
import ru.modulkassa.apiDto.atol.AtolDocument;
import ru.modulkassa.apiDto.atol.AtolTokenCreateResponse;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiFixture.AtolDocumentFixture;
import ru.modulkassa.common.constants.HttpStatus;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class AtolV4Service {

	public static Response getAtolV4Token(User user, HttpStatus status) {
		AtolCredentialRequest atolCredentialRequest = AtolDocumentFixture.getAtolCreds(user);

		return given()
				.contentType(ContentType.JSON)
				.when()
				.body(atolCredentialRequest)
				.post(BASE_URL + "/api/fn/possystem/v4/getToken")
				.then()
				.statusCode(status.getCode())
				.extract()
				.response();
	}

	public static Response createAtolV4Document(AtolTokenCreateResponse atolTokenCreateResponse, RetailPoint retailPoint,
												String docType, AtolDocument atolDocument, HttpStatus status) {

		return given()
				.contentType(ContentType.JSON)
				.when()
				.body(atolDocument)
				.queryParam("token", atolTokenCreateResponse.getToken())
				.post(BASE_URL + "/api/fn/possystem/v4/" + retailPoint.getId() + "/" + docType)
				.then()
				.statusCode(status.getCode())
				.extract()
				.response();
	}

	public static Response getAtolV4DocumentReport(RetailPoint retailPoint, String remoteId,
												   AtolTokenCreateResponse atolTokenCreateResponse, HttpStatus status) {

		return given()
				.contentType(ContentType.JSON)
				.when()
				.queryParam("token", atolTokenCreateResponse.getToken())
				.get(BASE_URL + "/api/fn/possystem/v4/" + retailPoint.getId() + "/report/" + remoteId)
				.then()
				.statusCode(status.getCode())
				.extract()
				.response();
	}
}
