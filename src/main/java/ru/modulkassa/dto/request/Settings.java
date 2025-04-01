package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Settings {

    private Boolean moveRemainsToNextShift;
    private Boolean postponeAllowed;
    private Boolean movePostponeToNextShift;
    private Boolean priceEditAllowed;
    private Boolean roundWithCardPayAllowed;
    private Boolean returnWithoutSaleAllowed;
    private Boolean disablePrintCheck;
    private Boolean useCompactMode;
    private Boolean disablePrintReport;
    private Boolean mixedPaymentAllowed;
    private Boolean freeSaleEnabled;
    private Boolean fiscalServiceEnabled;
    private Boolean allowToSendOrderToPrintReceipt;
    private Boolean autoCreatePrepaidDocumentWithFullPayment;
    private Boolean stopFnServiceOnErrors;
    private Integer defaultVatTag;
}
