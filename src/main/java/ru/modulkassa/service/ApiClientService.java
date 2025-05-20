package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.request.atol.AtolCreds;
import ru.modulkassa.dto.request.atol.DocumentAtolV5;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.atol.AtolToken;
import ru.modulkassa.dto.response.PosUserInfo;
import ru.modulkassa.util.RandomObjectGeneratorUtil;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Environment.BASE_URL;

public class ApiClientService {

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

    public static Response changeUserTariff(TariffInfo tariff, User user,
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

    public static Response connectRetailPointToKKM(String retailPointId,
                                                   PosUserInfo posUserInfoCreds, KKMInfo KKMInfo,
                                                   HttpStatus status) {
        return given()
                .auth().basic(posUserInfoCreds.getEmail(), posUserInfoCreds.getPassword())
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

    public static Response createIShopDocumentByV2Doc(AssociationInfo associationInfo, IShopDocument IShopDocument, HttpStatus status) {
        return given()
                .auth().basic(associationInfo.getUserName(), associationInfo.getPassword())
                .contentType(ContentType.JSON)
                .when()
                .body(IShopDocument)
                .post(BASE_URL + "/api/fn/v2/doc")
                .then()
                .log().ifValidationFails()
                .statusCode(status.getCode())
                .extract().response();
    }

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

    public static Response getAtolV5Token(User user, HttpStatus status) {
        AtolCreds atolCreds = RandomObjectGeneratorUtil.getAtolCreds(user);

        return given()
                .contentType(ContentType.JSON)
                .when()
                .body(atolCreds)
                .post(BASE_URL + "/api/fn/possystem/v5/getToken")
                .then()
                .log()
                .ifValidationFails()
                .statusCode(status.getCode())
                .extract()
                .response();
    }

    public static Response createAtolV5Document(AtolToken atolToken, RetailPoint retailPoint,
                                                String docType, DocumentAtolV5 documentAtolV5, HttpStatus status) {

        return given()
                .contentType(ContentType.JSON)
                .when()
                .body(documentAtolV5)
                .queryParam("token", atolToken.getToken())
                .post(BASE_URL + "/api/fn/possystem/v5/" + retailPoint.getId() + "/" + docType)
                .then()
                .log()
                .ifValidationFails()
                .statusCode(status.getCode())
                .extract()
                .response();
    }

    public static Response getAtolV5DocumentReport(RetailPoint retailPoint, String remoteId,
                                                   AtolToken atolToken, HttpStatus status) {

        return given()
                .contentType(ContentType.JSON)
                .when()
                .queryParam("token", atolToken.getToken())
                .get(BASE_URL + "/api/fn/possystem/v5/" + retailPoint.getId() + "/report/" + remoteId)
                .then()
                .log()
                .ifValidationFails()
                .statusCode(status.getCode())
                .extract()
                .response();
    }
}
