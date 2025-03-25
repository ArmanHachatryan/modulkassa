package ru.modulkassa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import ru.modulkassa.common.api.HttpStatus;
import ru.modulkassa.common.api.RetailPointType;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.response.AssociateDTO;
import ru.modulkassa.dto.response.PosUserDTO;

import static io.restassured.RestAssured.given;
import static ru.modulkassa.common.Constants.BASE_URL;

public class ApiClientService {

    public static Response deleteUser(UserDTO user, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .delete(BASE_URL + "/api/v1/user")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response registerUser(UserDTO body, HttpStatus status) {
        return given()
                .when()
                .contentType(ContentType.JSON)
                .body(body)
                .post(BASE_URL + "/api/v1/web-user")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response changeUserTariff(TariffDTO tariff, UserDTO user,
                                            UserDTO admin, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(tariff)
                .post(BASE_URL + "/api/v2/admin/user/" + user.getEmail() + "/feature-set")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createRetailPoint(UserDTO user, RetailPointType retailPointType,
                                             RetailPointDTO retailPoint, HttpStatus status) {
        String type = retailPointType.getName();
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(retailPoint)
                .post(BASE_URL + "/api/v1/retail-points?type=" + type)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createPosLinkToken(UserDTO user, String retailPointId,
                                              PosLinkTokenDto posLinkTokenDto, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(posLinkTokenDto)
                .put(BASE_URL + "/api/v1/retail-point/" + retailPointId)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response activateRetailPoint(UserDTO user,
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
                                                   PosUserDTO posUserCreds, KKMDTO kkmdto,
                                                   HttpStatus status) {
        return given()
                .auth().basic(posUserCreds.getEmail(), posUserCreds.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(kkmdto)
                .put(BASE_URL + "/api/v1/retail-point/" + retailPointId + "/kkm")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getKKMSlotId(UserDTO admin, String url, String fn, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .get(BASE_URL + "/api/v1/bfr-server/slot/?url=" + url +"&" + "fn=" + fn)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response getListBlockedSlotId(UserDTO admin, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .get(BASE_URL + "/api/v1/bfr-server/blocked-slots")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response unblockSlotId(UserDTO admin, String slotId, HttpStatus status) {
        return given()
                .auth().basic(admin.getEmail(), admin.getPassword())
                .when()
                .put(BASE_URL + "/api/v1/bfr-server/slot/" + slotId + "/unblock")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createAssociate(UserDTO user, String retailPointId, HttpStatus status) {
        return given()
                .auth().basic(user.getEmail(), user.getPassword())
                .when()
                .post(BASE_URL + "/api/fn/v1/associate/" + retailPointId)
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }

    public static Response createDocumentEPV2Doc(AssociateDTO associate, DocumentDTO document, HttpStatus status) {
        return given()
                .auth().basic(associate.getUserName(), associate.getPassword())
                .when()
                .contentType(ContentType.JSON)
                .body(document)
                .post(BASE_URL + "/api/fn/v2/doc")
                .then().log().ifError().statusCode(status.getCode())
                .extract().response();
    }
}
