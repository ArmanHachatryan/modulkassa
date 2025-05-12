package ru.modulkassa.util;

import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.response.*;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.service.MongoDatabaseService;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;
import static ru.modulkassa.common.constants.Tariff.STANDART;
import static ru.modulkassa.service.ApiClientService.changeUserTariff;
import static ru.modulkassa.util.DTOGeneratorUtil.getRandomUserDTO;
import static ru.modulkassa.util.DTOGeneratorUtil.getTariffDTO;

public class ApiHelperUtil {

    private static final Logger logger = LoggerFactory.getLogger(ApiHelperUtil.class);

    public static RetailPoint createDEMORetailPointFiscalServiceEnabled(User user) {
        RetailPoint retailPoint = DTOGeneratorUtil.getRandomRetailPointDTO();
        retailPoint.getSettings().setFiscalServiceEnabled(true);
        ApiClientService.createRetailPoint(user, RetailPointType.DEMO, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static RetailPoint createBlankRetailPoint(User user) {
        RetailPoint retailPoint = DTOGeneratorUtil.getRandomRetailPointDTO();
        ApiClientService.createRetailPoint(user, RetailPointType.BLANK, retailPoint, SUCCESS);
        logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static User createUser() {
        User user = getRandomUserDTO();
        ApiClientService.registerUser(user, SUCCESS);
        logger.info("Created account, email=" + user.getEmail() + " password=" + user.getPassword());
        return user;
    }

    public static User createUser(Role...roles) {
        User user = getRandomUserDTO();
        ApiClientService.registerUser(user, SUCCESS);
        String userRoles = MongoDatabaseService.setRoles(user.getEmail(), roles);
        logger.info("Created account, email=" + user.getEmail() + " password=" + user.getPassword() + " roles=" + userRoles);
        return user;
    }

    public static void deleteUser(User user) {
        ApiClientService.deleteUser(user, SUCCESS);
        logger.info("Deleted account=" + user.getEmail());
    }

    public static void giveUserTariffStandart(User user, User admin) {
        changeUserTariff(getTariffDTO(STANDART), user, admin, SUCCESS);
        logger.info("Gave " + user.getEmail() + " tariff " + STANDART);
    }

    public static String bindKKMToRetailPoint(User user, User admin, RetailPoint retailPoint, ru.modulkassa.common.constants.KKM kkm) {
        PosUserInfo posUserInfo = activateRetailPoint(user, retailPoint);
        return bindKKM(admin, posUserInfo, retailPoint, kkm);
    }

    private static PosUserInfo activateRetailPoint(User user, RetailPoint retailPoint) {
        PosLinkToken posLinkToken = DTOGeneratorUtil.getRandomPosLinkTokenDTO();
        ApiClientService.createPosLinkToken(user, retailPoint.getId(), posLinkToken, SUCCESS);
        logger.info(posLinkToken.toString());
        PosUserInfo posUserInfo = ApiClientService
                .activateRetailPoint(user, posLinkToken.getPosLinkToken(), SUCCESS)
                .as(PosUserInfo.class);
        logger.info(posUserInfo.toString());
        return posUserInfo;
    }

    private static String bindKKM(User admin, PosUserInfo posUserInfo, RetailPoint retailPoint, ru.modulkassa.common.constants.KKM kkm) {
        String slotId = ApiClientService.getKKMSlotId(admin, kkm.getUrl(), kkm.getFn(), SUCCESS)
                .as(String.class);
        logger.info("SlotId=" + slotId);
        KKMInfo kkmInfo = DTOGeneratorUtil.getKKMDTO(kkm.getSerialNo(), slotId);
        ApiClientService.connectRetailPointToKKM(retailPoint.getId(), posUserInfo, kkmInfo, SUCCESS);
        logger.info(kkmInfo.toString());
        return slotId;
    }

    public static AssociationInfo createAssociationForRetailPoint(User user, RetailPoint retailPoint) {
        AssociationInfo association = ApiClientService.createAssociate(user, retailPoint.getId(), SUCCESS)
                .as(AssociationInfo.class);
        logger.info(association.toString());
        return association;
    }

    @SneakyThrows
    private static IShopDocuments pollingRequestUntilGetExpectedState(User user, RetailPoint retailPoint, State state) {
        int times = 10;
        IShopDocuments IShopDocuments = null;
        for (int i = 0; i <= times; i++) {
            IShopDocuments = ApiClientService.getIShopDocs(user, retailPoint, SUCCESS).as(IShopDocuments.class);
            if (IShopDocuments.getData().get(0).getCurrentState().equals(state.name()))
                break;
            Thread.sleep(1000);
            if (i == times) logger.info("State waiting time is over");
        }

        return IShopDocuments;
    }

    public static IShopDocumentFullInfo getFirstIShopDocumentWaitForExpectedState(User user, RetailPoint retailPoint, State state) {
        IShopDocuments iShopDocuments = pollingRequestUntilGetExpectedState(user, retailPoint, state);
        IShopDocumentLittleInfo firstCheck = iShopDocuments
                .getData()
                .get(0);
        logger.info("iShopDocuments data " + iShopDocuments);
        IShopDocumentFullInfo iShopDocumentFullInfo = ApiClientService
                .getIShopDocById(user, retailPoint, firstCheck.getId(), SUCCESS)
                .as(IShopDocumentFullInfo.class);
        logger.info("First iShopDocument by id " + iShopDocumentFullInfo);
        return iShopDocumentFullInfo;
    }

    public static IShopDocument sendIShopDocumentByEndPointV2Doc(CheckDocType docType, AssociationInfo association) {
        IShopDocument iShopDocument = DTOGeneratorUtil.getRandomCheckDTO();
        iShopDocument.setDocType(docType.name());
        return sendDocumentEPV2(iShopDocument, association);
    }

    public static IShopDocument sendIShopDocumentByEndPointV2Doc(CheckCorrectionDocType docType, AssociationInfo association) {
        IShopDocument iShopDocument = DTOGeneratorUtil.getRandomCheckCorrectionDTO();
        iShopDocument.setDocType(docType.name());
        return sendDocumentEPV2(iShopDocument, association);
    }

    private static IShopDocument sendDocumentEPV2(IShopDocument iShopDocument, AssociationInfo association) {
        ApiClientService.sendDocumentEPV2Doc(association, iShopDocument , SUCCESS).as(AfterSendIShopDocument.class);
        logger.info(iShopDocument.toString());
        return iShopDocument;
    }

    public static ContragentData getFirstContragent(User user, RetailPoint retailPoint) {
        Contragents contragentsDTO = ApiClientService.getCatalogContragent(user, retailPoint, HttpStatus.SUCCESS )
                .then().extract().as(Contragents.class);
        logger.info(contragentsDTO.toString());
        return contragentsDTO.getData().get(0);
    }
}
