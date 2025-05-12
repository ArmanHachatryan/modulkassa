package ru.modulkassa.util;

import org.assertj.core.api.SoftAssertions;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.TextMessage;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.response.FiscalInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.dto.response.Status;

public class AssertUtil {
    public static void iShopDocumentRootAsserts(IShopDocumentFullInfo actual, IShopDocument expected) {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getCreationDateTime()).isEqualTo(expected.getCheckoutDateTime());
            softly.assertThat(actual.getDocType()).isEqualTo(expected.getDocType());
            softly.assertThat(actual.getDocNum()).isEqualTo(expected.getDocNum());
            softly.assertThat(actual.getRemoteId()).isEqualTo(expected.getId());
            softly.assertThat(actual.getDocSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actual.getTaxMode()).isEqualTo(expected.getTaxMode());
            softly.assertThat(actual.getCorrectionInfoDTO()).isEqualTo(expected.getCorrectionInfo());
        });
    }

    public static void iShopDocumentPositionsAsserts(IShopDocumentFullInfo actual, IShopDocument expected) {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getPositions())
                    .usingElementComparator(HelperUtil.COMPARATOR)
                    .isEqualTo(expected.getInventPositions());
        });
    }

    public static void iShopDocumentFiscalInfoAsserts(IShopDocumentFullInfo actual, IShopDocument expected
            , String docTypeFiscalName, KKM kkm) {
        FiscalInfo actualFiscalInfo = actual.getStatus().getFiscalInfo();
        SoftAssertions.assertSoftly(softly -> {

            softly.assertThat(actualFiscalInfo.getCheckType()).isEqualTo(docTypeFiscalName);
            softly.assertThat(actualFiscalInfo.getKktNumber()).isEqualTo(kkm.getSerialNo());
            softly.assertThat(actualFiscalInfo.getFnNumber()).isEqualTo(kkm.getFn());
            softly.assertThat(actualFiscalInfo.getSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getShiftNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getCheckNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(HelperUtil.isValidTimestampFormat(actualFiscalInfo.getDate()))
                    .as(TextMessage.TIMESTAMP_PATTERN + actualFiscalInfo.getDate())
                    .isTrue();
        });
    }

    public static void iShopDocumentStatusAsserts(IShopDocumentFullInfo actual, IShopDocument expected) {
        SoftAssertions.assertSoftly(softly -> {
            Status actualStatus = actual.getStatus();
            softly.assertThat(actualStatus.getMessage()).isEqualTo("Document successfully completed with no callback");
            softly.assertThat(actualStatus.getFailureInfo()).isNull();
            softly.assertThat(HelperUtil.isValidTimestampFormat(actualStatus.getTimeStatusChanged()))
                    .as(TextMessage.TIMESTAMP_PATTERN + actualStatus.getTimeStatusChanged())
                    .isTrue();
        });
    }

    public static void iShopDocumentPaymentsAsserts(IShopDocumentFullInfo actual, IShopDocument expected) {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getPayments()).isEqualTo(expected.getMoneyPositions());
        });
    }

    public static boolean isUuid(String input) {
        return input.matches("^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}$");
    }

}
