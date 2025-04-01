package api.tests;

import api.base.UserAdminBaseAPITest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.api.CheckCorrectionDocType;
import ru.modulkassa.common.api.CheckDocType;
import ru.modulkassa.common.api.KKM;
import ru.modulkassa.common.api.State;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;

public class IShopDocumentTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected String slotId;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOWithFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @ParameterizedTest
    @EnumSource(CheckDocType.class)
    public void successFiscalIShopCheckV2DocTest(CheckDocType docType) {
        ApiHelperUtil.sendCheckEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo iShopDocumentResponse = ApiHelperUtil
                .getFirstIShopDocument(user, retailPoint, State.COMPLETED);

        Assertions.assertEquals(State.COMPLETED.name(), iShopDocumentResponse.getStatus().getStatus());
        Assertions.assertEquals(docType.name(), iShopDocumentResponse.getDocType());
    }

    @ParameterizedTest
    @EnumSource(value = CheckCorrectionDocType.class,
                names = {"SALE_RETURN_CORRECTION", "BUY_RETURN_CORRECTION"},
                mode = EnumSource.Mode.EXCLUDE)
    public void successFiscalIShopCheckCorrectionV2DocTest(CheckCorrectionDocType docType) {
        ApiHelperUtil.sendCheckCorrectionEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo iShopDocumentResponse = ApiHelperUtil
                .getFirstIShopDocument(user, retailPoint, State.COMPLETED);

        Assertions.assertEquals(State.COMPLETED.name(), iShopDocumentResponse.getStatus().getStatus());
        Assertions.assertEquals(docType.name(), iShopDocumentResponse.getDocType());
    }
}
