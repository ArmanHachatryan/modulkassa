package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.api.HttpStatus;
import ru.modulkassa.common.api.RetailPointType;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.PosUserInfo;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Constants.BASE_URL;

public class ApiClientService {

    public static Response deleteUser(User user, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .delete(BASE_URL + "/api/v1/user")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response registerUser(User body, HttpStatus status) {
        return given()
                .when()
                .contentType(ContentType.JSON)
                .body(body)
                .post(BASE_URL + "/api/v1/web-user")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response changeUserTariff(TariffInfo tariff, User user,
                                            User admin, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(tariff)
                .post(BASE_URL + "/api/v2/admin/user/" + user.getEmail() + "/feature-set")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createRetailPoint(User user, RetailPointType retailPointType,
                                             RetailPoint retailPoint, HttpStatus status) {
        String type = retailPointType.name();
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(retailPoint)
                .post(BASE_URL + "/api/v1/retail-points?type=" + type)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createPosLinkToken(User user, String retailPointId,
                                              PosLinkToken posLinkToken, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(posLinkToken)
                .put(BASE_URL + "/api/v1/retail-point/" + retailPointId)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response activateRetailPoint(User user,
                                               Integer posLinkToken, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .post(BASE_URL + "/api/v1/pos-user?posLinkToken=" + posLinkToken)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response connectRetailPointToKKM(String retailPointId,
                                                   PosUserInfo posUserInfoCreds, KKMInfo KKMInfo,
                                                   HttpStatus status) {
        return given()
                .auth().basic(posUserInfoCreds.getEmail(), posUserInfoCreds.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(KKMInfo)
                .put(BASE_URL + "/api/v1/retail-point/" + retailPointId + "/kkm")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getKKMSlotId(User admin, String url, String fn, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .get(BASE_URL + "/api/v1/bfr-server/slot/?url=" + url +"&" + "fn=" + fn)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getListBlockedSlotId(User admin, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .get(BASE_URL + "/api/v1/bfr-server/blocked-slots")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response unblockSlotId(User admin, String slotId, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .put(BASE_URL + "/api/v1/bfr-server/slot/" + slotId + "/unblock")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createAssociate(User user, String retailPointId, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .post(BASE_URL + "/api/fn/v1/associate/" + retailPointId)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response sendDocumentEPV2Doc(AssociationInfo associationInfo, IShopDocument IShopDocument, HttpStatus status) {
        return given()
                .auth().basic(associationInfo.getUserName(), associationInfo.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(IShopDocument)
                .post(BASE_URL + "/api/fn/v2/doc")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getIShopDocs(User user, RetailPoint retailPoint, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .queryParam("start=0")
                .queryParam("count=50")
                .queryParam("q=")
                .queryParam("sortField=checkoutDateTime")
                .queryParam("sortDirection=desc")
                .contentType(ContentType.JSON)
                .get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getIShopDocById(User user, RetailPoint retailPoint, String documentId, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .get(BASE_URL + "/api/fn/v1/retail-point/" + retailPoint.getId() + "/docs/" + documentId)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }
}
