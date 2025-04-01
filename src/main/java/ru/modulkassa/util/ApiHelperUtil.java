package ru.modulkassa.util;

import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.api.CheckCorrectionDocType;
import ru.modulkassa.common.api.CheckDocType;
import ru.modulkassa.common.api.RetailPointType;
import ru.modulkassa.common.api.State;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.response.*;
import ru.modulkassa.service.ApiClientService;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;
import static ru.modulkassa.common.api.Role.ADMIN;
import static ru.modulkassa.common.api.Role.APIUSER;
import static ru.modulkassa.common.api.Tariff.STANDART;
import static ru.modulkassa.service.ApiClientService.changeUserTariff;
import static ru.modulkassa.service.ApiClientService.registerUser;
import static ru.modulkassa.service.MongoDatabaseService.setRoles;
import static ru.modulkassa.util.DTOGeneratorUtil.getRandomUserDTO;
import static ru.modulkassa.util.DTOGeneratorUtil.getTariffDTO;

public class ApiHelperUtil {

    private static final Logger logger = LoggerFactory.getLogger(ApiHelperUtil.class);

    public static RetailPoint createRetailPointDEMOWithFiscalServiceEnabled(User user) {
        RetailPoint retailPoint = DTOGeneratorUtil.getRandomRetailPointDTO();
        retailPoint.getSettings().setFiscalServiceEnabled(true);

        ApiClientService.createRetailPoint(
                user,
                RetailPointType.DEMO,
                retailPoint,
                SUCCESS);

        logger.info("RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
        return retailPoint;
    }

    public static User createUser() {
        User user = getRandomUserDTO();
        registerUser(user, SUCCESS);
        logger.info("Created, userEmail=" + user.getEmail() + " password=" + user.getPassword());
        return user;
    }

    public static void deleteUser(User user) {
        ApiClientService.deleteUser(user, SUCCESS);
        logger.info("User was deleted - " + user.getEmail());
    }

    public static User createAdmin() {
        User admin = getRandomUserDTO();
        String adminEmail = "admin." + admin.getEmail();
        admin.setEmail(adminEmail);
        registerUser(admin, SUCCESS);
        String roles = setRoles(admin.getEmail(), ADMIN, APIUSER);
        logger.info("Created UserEmail=" + admin.getEmail() + " password=" + admin.getPassword() + " roles=" + roles);
        return admin;
    }

    public static void giveUserTariffStandart(User user, User admin) {
        changeUserTariff(getTariffDTO(STANDART), user, admin, SUCCESS);
        logger.info("userEmail=" +  user.getEmail() + ", tariff=" + STANDART);
    }

    public static String bindKKMToRetailPoint(User user, User admin, RetailPoint retailPoint, ru.modulkassa.common.api.KKM kkm) {
        PosUserInfo posUserInfo = activateRetailPoint(user, retailPoint);
        String slotId = bindKKM(admin, posUserInfo, retailPoint, kkm);
        logger.info("Success bind: KKM="+kkm + ", slotId=" + slotId + ", retailPointId=" + retailPoint.getId());
        return slotId;
    }

    private static PosUserInfo activateRetailPoint(User user, RetailPoint retailPoint) {
        PosLinkToken posLinkToken = DTOGeneratorUtil.getRandomPosLinkTokenDTO();
        ApiClientService.createPosLinkToken(
                user,
                retailPoint.getId(),
                posLinkToken,
                SUCCESS
        );

        return ApiClientService
                .activateRetailPoint(user, posLinkToken.getPosLinkToken(), SUCCESS)
                .as(PosUserInfo.class);
    }

    private static String bindKKM(User admin, PosUserInfo posUserInfo, RetailPoint retailPoint, ru.modulkassa.common.api.KKM kkm) {
        String slotId = ApiClientService.getKKMSlotId(
                admin,
                kkm.getUrl(),
                kkm.getFn(),
                SUCCESS
        ).as(String.class);

        KKMInfo KKMInfo = DTOGeneratorUtil.getKKMDTO(kkm.getSerialNo(), slotId);

        ApiClientService.connectRetailPointToKKM(
                retailPoint.getId(),
                posUserInfo,
                KKMInfo,
                SUCCESS
        );

        return slotId;
    }

    public static AssociationInfo createAssociationForRetailPoint(User user, RetailPoint retailPoint) {
        AssociationInfo association = ApiClientService.createAssociate(user, retailPoint.getId(), SUCCESS)
                .as(AssociationInfo.class);
        logger.info("Association=" + association.toString());
        return association;
    }

    @SneakyThrows
    private static IShopDocuments pollingRequestUntilGetExpectedState(User user, RetailPoint retailPoint, State state) {
        IShopDocuments IShopDocuments = null;
        for (int i = 0; i < 10; i++) {
            Thread.sleep(1000);
            IShopDocuments = ApiClientService.getIShopDocs(user, retailPoint, SUCCESS).as(IShopDocuments.class);
            if (IShopDocuments.getData().get(0).getCurrentState().equals(state.name()))
                break;
        }

        return IShopDocuments;
    }

    public static IShopDocumentFullInfo getFirstIShopDocument(User user, RetailPoint retailPoint, State state) {
        IShopDocuments IShopDocuments = pollingRequestUntilGetExpectedState(user, retailPoint, state);
        IShopDocumentLittleInfo firstCheck = IShopDocuments
                .getData()
                .get(0);

        return ApiClientService.getIShopDocById(user, retailPoint, firstCheck.getId(), SUCCESS)
                .as(IShopDocumentFullInfo.class);
    }

    public static IShopDocument sendCheckEPV2Doc(CheckDocType docType, AssociationInfo association) {
        IShopDocument check = DTOGeneratorUtil.getRandomCheckDTO();
        check.setDocType(docType.name());
        ApiClientService.sendDocumentEPV2Doc(association, check , SUCCESS);
        return check;
    }

    public static IShopDocument sendCheckCorrectionEPV2Doc(CheckCorrectionDocType docType, AssociationInfo association) {
        IShopDocument check = DTOGeneratorUtil.getRandomCheckCorrectionDTO();
        check.setDocType(docType.name());
        ApiClientService.sendDocumentEPV2Doc(association, check , SUCCESS);
        return check;
    }
}
