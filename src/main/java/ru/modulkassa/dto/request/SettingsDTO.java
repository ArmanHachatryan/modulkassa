package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SettingsDTO {

    private boolean moveRemainsToNextShift;
    private boolean postponeAllowed;
    private boolean movePostponeToNextShift;
    private boolean priceEditAllowed;
    private boolean roundWithCardPayAllowed;
    private boolean returnWithoutSaleAllowed;
    private boolean disablePrintCheck;
    private boolean useCompactMode;
    private boolean disablePrintReport;
    private boolean mixedPaymentAllowed;
    private boolean freeSaleEnabled;
    private boolean fiscalServiceEnabled;
    private boolean allowToSendOrderToPrintReceipt;
    private boolean autoCreatePrepaidDocumentWithFullPayment;
    private boolean stopFnServiceOnErrors;
    private int defaultVatTag;
}
