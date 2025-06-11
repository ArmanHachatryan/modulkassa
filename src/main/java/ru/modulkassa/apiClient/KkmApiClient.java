package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.dto.kkm.KKMInfo;
import ru.modulkassa.dto.kkm.PosUser;
import ru.modulkassa.dto.retailPoint.PosLinkToken;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.fixture.KkmFixture;
import ru.modulkassa.fixture.RetailPointFixture;
import ru.modulkassa.service.KkmService;
import ru.modulkassa.service.RetailPointService;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class KkmApiClient {

	static final Logger logger = LoggerFactory.getLogger(KkmApiClient.class);

	public static String bindKkmToRetailPointAndGetSlotId(User user, User admin, RetailPoint retailPoint, KKM kkm) {
		Integer posLinkToken = createPosLinkToken(user, retailPoint);
		PosUser posUser = getPosUserInfo(user, posLinkToken);
		String slotId = getSlotId(admin, kkm);
		bindRetailPoint(posUser, retailPoint, kkm, slotId);
		return slotId;
	}

	private static Integer createPosLinkToken(User user, RetailPoint retailPoint) {
		PosLinkToken posLinkToken = RetailPointFixture.getPosLinkToken();
		KkmService.createPosLinkToken(user, retailPoint.getId(), posLinkToken, SUCCESS);
		logger.info(posLinkToken.toString());
		return posLinkToken.getPosLinkToken();
	}

	private static PosUser getPosUserInfo(User user, Integer posLinkToken) {
		PosUser posUser = RetailPointService
				.activateRetailPoint(user, posLinkToken, SUCCESS)
				.as(PosUser.class);

		logger.info(posUser.toString());
		return posUser;
	}

	private static String getSlotId(User admin, KKM kkm) {
		String slotId = KkmService.getKKMSlotId(admin, kkm.getUrl(), kkm.getFn(), SUCCESS).as(String.class);
		logger.info("SlotId=" + slotId);
		return slotId;
	}

	private static void bindRetailPoint(PosUser posUser, RetailPoint retailPoint,
										KKM kkm, String slotId) {
		KKMInfo kkmInfo = KkmFixture.getKKM(kkm.getSerialNo(), slotId);
		KkmService.connectRetailPointToKKM(retailPoint.getId(), posUser, kkmInfo, SUCCESS);
		logger.info(kkmInfo.toString());
	}

	public static void unblockSlotId(User admin, String slotId) {
		KkmService.unblockSlotId(admin, slotId, SUCCESS);
	}
}
