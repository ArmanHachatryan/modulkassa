package api.tests;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.Reason;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.DocumentNumNullError;
import ru.modulkassa.dto.response.Error;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.DTOGeneratorUtil;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class IShopDocumentTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @ParameterizedTest
    @Description("Ручная смена статуса чеков Интернет-магазина")
    @EnumSource(value = State.class,
            names = {"PRINTED"},
            mode = EnumSource.Mode.EXCLUDE)
    public void successChangeIShopDocumentStateTest(State state) {
        IShopDocument expected = DTOGeneratorUtil.getRandomIShopDocument();
        ApiClientService.sendDocumentEPV2Doc(association, expected, SUCCESS);
        ApiClientService.changeIShopDocumentState(admin, retailPoint, expected.getId(), state, SUCCESS);
        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, state);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(state.name());
    }

    @Test
    @Description("Нельзя создать чек коррекции, если в теле correctionInfo documentNum:null и reason:'BY_ORDER'")
    public void checkCorrectionDocNumIsNullReasonByOrderTest() {
        IShopDocument expected = DTOGeneratorUtil.getRandomCheckCorrectionDTO();
        expected.getCorrectionInfo().setDocumentNum(null);
        expected.getCorrectionInfo().setReason(Reason.BY_ORDER.name());
        DocumentNumNullError actual = ApiClientService.sendDocumentEPV2Doc(association, expected, HttpStatus.BAD_REQUEST)
                .as(DocumentNumNullError.class);

        Error actualErrors = actual.getErrors().get(0);
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
            softly.assertThat(actualErrors.getField()).isEqualTo("correctionInfo");
            softly.assertThat(actualErrors.getRejectedValue().getReason()).isEqualTo(expected.getCorrectionInfo().getReason());
            softly.assertThat(actualErrors.getRejectedValue().getDocumentNum()).isNull();
            softly.assertThat(actualErrors.getRejectedValue().getDocumentDate()).isNotNull();
            softly.assertThat(actualErrors.getDefaultMessage()).isEqualTo("Field should be present");
            softly.assertThat(actual.getPath()).isEqualTo("/fn/v2/doc");
        });

    }
}
