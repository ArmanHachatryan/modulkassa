package ru.modulkassa.util;

import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.request.atol.DocumentAtolV5;
import ru.modulkassa.dto.response.*;
import ru.modulkassa.dto.response.atol.AfterSendAtolDocument;
import ru.modulkassa.dto.response.atol.AtolReport;
import ru.modulkassa.dto.response.atol.AtolToken;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.service.MongoDatabaseService;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;
import static ru.modulkassa.common.constants.Tariff.STANDART;
import static ru.modulkassa.service.ApiClientService.changeUserTariff;
import static ru.modulkassa.util.RandomObjectGeneratorUtil.getUser;
import static ru.modulkassa.util.RandomObjectGeneratorUtil.getTariff;

public class ApiHandlerUtil {

    private static final Logger logger = LoggerFactory.getLogger(ApiHandlerUtil.class);

    public static RetailPoint createDemoRetailPoint(User user) {
        RetailPoint retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        ApiClientService.createRetailPoint(user, RetailPointType.DEMO, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static RetailPoint createDemoRetailPoint(User user, RetailPoint retailPoint) {
        ApiClientService.createRetailPoint(user, RetailPointType.DEMO, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static RetailPoint createBlankRetailPoint(User user) {
        RetailPoint retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        ApiClientService.createRetailPoint(user, RetailPointType.BLANK, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static RetailPoint createBlankRetailPoint(User user, RetailPoint retailPoint) {
        ApiClientService.createRetailPoint(user, RetailPointType.BLANK, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static User createUser() {
        User user = getUser();
        ApiClientService.registerUser(user, SUCCESS);
        logger.info("Created account, email=" + user.getEmail() + " password=" + user.getPassword());
        return user;
    }

    public static User createUser(Role...roles) {
        User user = createUser();
        String userRoles = MongoDatabaseService.setRoles(user.getEmail(), roles);
        logger.info(user.getEmail() + " roles=" + userRoles);
        return user;
    }

    public static void deleteUser(User user) {
        ApiClientService.deleteUser(user, SUCCESS);
        logger.info("Deleted account=" + user.getEmail());
    }

    public static void giveUserTariffStandart(User user, User admin) {
        changeUserTariff(getTariff(STANDART), user, admin, SUCCESS);
        logger.info(user.getEmail() + " tariff=" + STANDART);
    }

    public static String bindKKMToRetailPoint(User user, User admin, RetailPoint retailPoint, KKM kkm) {
        Integer posLinkToken = createPosLinkToken(user, retailPoint);
        PosUserInfo posUserInfo = getPosUserInfo(user, posLinkToken);
        String slotId = getSlotId(admin, kkm);
        bindRetailPoint(posUserInfo, retailPoint, kkm, slotId);
        return slotId;
    }

    private static Integer createPosLinkToken(User user, RetailPoint retailPoint) {
        PosLinkToken posLinkToken = RandomObjectGeneratorUtil.getPosLinkToken();
        ApiClientService.createPosLinkToken(user, retailPoint.getId(), posLinkToken, SUCCESS);
        logger.info(posLinkToken.toString());
        return posLinkToken.getPosLinkToken();
    }

    private static PosUserInfo getPosUserInfo(User user, Integer posLinkToken) {
        PosUserInfo posUserInfo = ApiClientService
                .activateRetailPoint(user, posLinkToken, SUCCESS)
                .as(PosUserInfo.class);

        logger.info(posUserInfo.toString());
        return posUserInfo;
    }

    private static String getSlotId(User admin, KKM kkm) {
        String slotId = ApiClientService.getKKMSlotId(admin, kkm.getUrl(), kkm.getFn(), SUCCESS).as(String.class);
        logger.info("SlotId=" + slotId);
        return slotId;
    }

    private static void bindRetailPoint(PosUserInfo posUserInfo, RetailPoint retailPoint,
                                        KKM kkm, String slotId) {
        KKMInfo kkmInfo = RandomObjectGeneratorUtil.getKKM(kkm.getSerialNo(), slotId);
        ApiClientService.connectRetailPointToKKM(retailPoint.getId(), posUserInfo, kkmInfo, SUCCESS);
        logger.info(kkmInfo.toString());
    }

    public static AssociationInfo createAssociationForRetailPoint(User user, RetailPoint retailPoint) {
        AssociationInfo association = ApiClientService.createAssociate(user, retailPoint.getId(), SUCCESS)
                .as(AssociationInfo.class);
        logger.info(association.toString());
        return association;
    }

    @SneakyThrows
    private static IShopDocumentLittleInfo waitIShopDocumentStateBe(User user, RetailPoint retailPoint, State state) {
        int times = 15;
        IShopDocuments iShopDocuments = null;
        String expectedState = state.name();
        for (int i = 0; i <= times; i++) {
            Thread.sleep(1000);
            iShopDocuments = ApiClientService.getIShopDocuments(user, retailPoint, SUCCESS).as(IShopDocuments.class);
            String currentState = iShopDocuments.getData().get(0).getCurrentState();
            if (currentState.equals(expectedState)) break;
            if (i == times) {
                logger.info("State waiting time is over");
                Assertions.assertThat(currentState).isEqualTo(expectedState);
            }
        }

        logger.info("iShopDocuments data " + iShopDocuments);
        return iShopDocuments.getData().get(0);
    }

    public static IShopDocumentFiscalled getFirstIShopDocumentAfterWaitStateBe(User user, RetailPoint retailPoint, State state) {
        IShopDocumentLittleInfo document = waitIShopDocumentStateBe(user, retailPoint, state);
        return getIShopDocumentById(user, retailPoint, document.getId());
    }

    private static IShopDocumentFiscalled getIShopDocumentById(User user, RetailPoint retailPoint, String id) {
        IShopDocumentFiscalled iShopDocument = ApiClientService
                .getIShopDocumntById(user, retailPoint, id, SUCCESS)
                .as(IShopDocumentFiscalled.class);
        logger.info("First iShopDocument by id " + iShopDocument);
        return iShopDocument;
    }

    public static IShopDocument createIShopDocumentByV2Doc(CheckDocType docType, AssociationInfo association) {
        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        iShopDocument.setDocType(docType.name());
        return createIShopDocumentByV2Doc(iShopDocument, association);
    }

    public static IShopDocument createIShopDocumentByV2Doc(CheckCorrectionDocType docType, AssociationInfo association) {
        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentCheckCorrection();
        iShopDocument.setDocType(docType.name());
        return createIShopDocumentByV2Doc(iShopDocument, association);
    }

    public static IShopDocument createIShopDocumentByV2Doc(IShopDocument iShopDocument, AssociationInfo association) {
        ApiClientService
                .createIShopDocumentByV2Doc(association, iShopDocument , SUCCESS)
                .as(AfterSendIShopDocument.class);

        logger.info(iShopDocument.toString());
        return iShopDocument;
    }

    public static void changeIShopDocumentFiscalState(User admin, RetailPoint retailPoint,
                                                      IShopDocument iShopDocument, State state) {

        ApiClientService.changeIShopDocumentState(admin, retailPoint, iShopDocument.getId(), state, SUCCESS);
        logger.info("State changed to " + state.name());
    }

    public static DocumentNumNullError createBadIShopDocument(IShopDocument document, AssociationInfo association) {
        DocumentNumNullError response = ApiClientService
                .createIShopDocumentByV2Doc(association, document, HttpStatus.BAD_REQUEST)
                .as(DocumentNumNullError.class);

        logger.info(response.toString());
        return response;
    }

    public static ContragentData getFirstContragent(User user, RetailPoint retailPoint) {
        Contragents contragentsDTO = ApiClientService.getCatalogContragent(user, retailPoint, HttpStatus.SUCCESS )
                .then().extract().as(Contragents.class);
        logger.info(contragentsDTO.toString());
        return contragentsDTO.getData().get(0);
    }

    public static AtolToken getTokenAtolV5(User user) {
        AtolToken atolToken = ApiClientService.getAtolV5Token(user, SUCCESS).as(AtolToken.class);
        logger.info(atolToken.toString());
        return atolToken;
    }

    public static AfterSendAtolDocument createAtolV5Document(AtolToken atolToken, RetailPoint retailPoint,
                                                             String docType, DocumentAtolV5 documentAtolV5) {

        AfterSendAtolDocument response = ApiClientService
                .createAtolV5Document(atolToken, retailPoint, docType, documentAtolV5, SUCCESS)
                .as(AfterSendAtolDocument.class);

        logger.info(documentAtolV5.toString());
        return response;
    }

    public static void unblockSlotId(User admin, String slotId) {
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);
    }

    public static AtolReport getAtolV5DocumentReportByUUID(RetailPoint retailPoint,
                                                           AfterSendAtolDocument afterSendAtolDocument,
                                                           AtolToken atolToken, AtolStatus atolStatus) {

        return waitAtolV5DocumentToBe(retailPoint, afterSendAtolDocument, atolToken, atolStatus);
    }

    @SneakyThrows
    private static AtolReport waitAtolV5DocumentToBe(RetailPoint retailPoint, AfterSendAtolDocument response,
                                                     AtolToken atolToken, AtolStatus status) {
        int times = 15;
        AtolReport atolReport = null;
        String expectedStatus = status.getName();
        for (int i = 0; i <= times; i++) {
            Thread.sleep(1000);
            atolReport = ApiClientService.getAtolV5DocumentReport(retailPoint, response.getUuid(), atolToken, SUCCESS)
                    .as(AtolReport.class);

            if (atolReport.getStatus().equals(expectedStatus)) break;
            if (i == times) {
                logger.info("State waiting time is over");
                Assertions.assertThat(atolReport.getStatus()).isEqualTo(expectedStatus);
            }
        }

        logger.info(atolReport.toString());
        return atolReport;
    }
}
