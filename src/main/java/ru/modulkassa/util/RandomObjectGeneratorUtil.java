package ru.modulkassa.util;

import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.CorrectionInfo;
import ru.modulkassa.dto.InventPosition;
import ru.modulkassa.dto.MoneyPosition;
import ru.modulkassa.dto.request.*;
import ru.modulkassa.dto.request.atol.*;

import java.util.ArrayList;
import java.util.List;

public class RandomObjectGeneratorUtil {

    public static User getUser() {
        return User.builder()
                .email(RandomDataGeneratorUtil.generateEmail())
                .password(RandomDataGeneratorUtil.generatePassword())
                .phone(RandomDataGeneratorUtil.generateNumber())
                .userName(RandomDataGeneratorUtil.generateUserFullName())
                .userCompanyName(RandomDataGeneratorUtil.generateCompanyName())
                .build();
    }

    public static RetailPoint getRetailPoint() {
        return RetailPoint.builder()
                .inn(RandomDataGeneratorUtil.generateLegalInn())
                .id(RandomDataGeneratorUtil.generateGUID())
                .address(RandomDataGeneratorUtil.generateAddress())
                .name(RandomDataGeneratorUtil.generateCompanyName())
                .phone(RandomDataGeneratorUtil.generateNumber())
                .settings(getSettings())
                .build();
    }

    private static Settings getSettings() {
        return Settings.builder()
                .defaultVatTag(RandomDataGeneratorUtil.generateEnumValue(VatTag.class).getValue())
                .build();
    }

    public static TariffInfo getTariff(Tariff tariff) {
        return TariffInfo.builder()
                .name(tariff.getName())
                .build();
    }

    public static PosLinkToken getPosLinkToken() {
        return PosLinkToken.builder()
                .posLinkToken(RandomDataGeneratorUtil.generatePosLinkToken())
                .build();
    }


    public static KKMInfo getKKM(String serialNo, String slotId) {

        DeviceParam deviceParamDTO = getDeviceParam(slotId);

        return KKMInfo.builder()
                .modelName("BFR")
                .serialNo(serialNo)
                .deviceId("1")
                .fiscalled(true)
                .withOFD(true)
                .shiftNum(2)
                .fnVersion("fn debug v 2.14")
                .fnSoftware("отладочная версия")
                .firmwareVersion(" 1.2.18 ")
                .factoryNo("2019082100100060")
                .model("BFR112FS")
                .softwarePlatform("Linux")
                .softwareVersion("1.2")
                .deviceParam(deviceParamDTO)
                .build();
    }

    private static DeviceParam getDeviceParam(String slotId) {
        return DeviceParam.builder()
                .slotId(slotId)
                .build();
    }

    public static IShopDocument getAPIIShopDocumentCheque() {
        String docType = RandomDataGeneratorUtil.generateCheckDocType().name();
        String taxMode = RandomDataGeneratorUtil.generateTaxMode().name();

        ArrayList<InventPosition> inventPositionsArray = getInventPositions();
        ArrayList<MoneyPosition> moneyPositionArrayList = getMoneyPositions(inventPositionsArray);

        return IShopDocument.builder()
                .id(RandomDataGeneratorUtil.generateGUID())
                .docNum(RandomDataGeneratorUtil.generateGUID())
                .docType(docType)
                .checkoutDateTime(RandomDataGeneratorUtil.generateCurrentIsoTimestamp())
                .email(RandomDataGeneratorUtil.generateEmail())
                .printReceipt(RandomDataGeneratorUtil.generateBoolean())
                .cashierName(RandomDataGeneratorUtil.generateUserFullName())
                .taxMode(taxMode)
                .inventPositions(inventPositionsArray)
                .moneyPositions(moneyPositionArrayList)
                .build();
    }

    public static IShopDocument getAPIIShopDocumentChequeCorrection() {
        String docType = RandomDataGeneratorUtil.generateEnumValue(CheckCorrectionDocType.class).name();

        IShopDocument IShopDocument = getAPIIShopDocumentCheque();
        IShopDocument.setDocType(docType);
        IShopDocument.setCorrectionInfo(getCorrectionInfo());

        return IShopDocument;
    }

    public static CorrectionInfo getCorrectionInfo() {
        String reason = RandomDataGeneratorUtil.generateReason().name();
        String fiscalSign = RandomDataGeneratorUtil.generateBoolean() ? RandomDataGeneratorUtil.generateFiscalSign() : null;

        return CorrectionInfo.builder()
                .documentDate(RandomDataGeneratorUtil.generateCurrentIsoTimestamp())
                .documentNum(RandomDataGeneratorUtil.generateDocumentNum())
                .reason(reason)
                .fiscalSign(fiscalSign)
                .build();
    }

    private static InventPosition getInventPosition() {

        return InventPosition.builder()
                .barcode(RandomDataGeneratorUtil.generateBarcode())
                .name(RandomDataGeneratorUtil.generateItemName())
                .measure(RandomDataGeneratorUtil.generateEnumValue(Measure.class).name())
                .price(RandomDataGeneratorUtil.generatePrice())
                .quantity(RandomDataGeneratorUtil.generateWholeQuantity())
                .vatTag(RandomDataGeneratorUtil.generateEnumValue(VatTag.class).getValue())
                .paymentObject(RandomDataGeneratorUtil.generateEnumValue(PaymentObject.class).name())
                .paymentMethod(RandomDataGeneratorUtil.generatePaymentMethod().name())
                .agentInfo(null)
                .supplierInfo(null)
                .build();
    }

    private static ArrayList<InventPosition> getInventPositions() {
        ArrayList<InventPosition> inventPositionArrayList = new ArrayList<>();
        for (int i = 0; i < RandomDataGeneratorUtil.generateWholeQuantity(); i++) {
            inventPositionArrayList.add(getInventPosition());
        }
        return inventPositionArrayList;
    }

    private static ArrayList<MoneyPosition> getMoneyPositions(ArrayList<InventPosition> inventPositionArray) {
        ArrayList<MoneyPosition> moneyPositionArrayList = new ArrayList<>();
        double sum = 0.0;
        for (var inventPosition : inventPositionArray) {
            sum += inventPosition.getPrice() * inventPosition.getQuantity();
        }
        sum = HelperUtil.round(sum, 2);

        MoneyPosition moneyPosition = getMoneyPosition(sum);

        moneyPositionArrayList.add(moneyPosition);
        return moneyPositionArrayList;
    }

    private static MoneyPosition getMoneyPosition(double sum) {
         return MoneyPosition.builder()
                .sum(sum)
                .paymentType(RandomDataGeneratorUtil.generatePaymentType().name())
                .build();
    }

    public static AtolCreds getAtolCreds(User user) {
        return AtolCreds.builder()
                .login(user.getEmail())
                .pass(user.getPassword())
                .build();
    }

    public static DocumentAtolV5 getAtolV5Document() {
        Receipt receipt = getReceipt();

        return DocumentAtolV5.builder()
                .timestamp(RandomDataGeneratorUtil.generateDateTime())
                .external_id(RandomDataGeneratorUtil.generateGUID())
                .receipt(receipt)
                .build();
    }

    public static DocumentAtolV5 getAtolV5CorrectionDocument() {
        Receipt receipt = getReceipt();
        receipt.setCorrection_info(getCorrectionInfo());

        return DocumentAtolV5.builder()
                .timestamp(RandomDataGeneratorUtil.generateDateTime())
                .external_id(RandomDataGeneratorUtil.generateGUID())
                .receipt(receipt)
                .build();
    }

    private static Receipt getReceipt() {
        Item item = getItem();
        ArrayList<Item> items = new ArrayList<>(List.of(item));

        Payment payment = getPayment();
        payment.setSum(item.getSum());
        ArrayList<Payment> payments = new ArrayList<>(List.of(payment));

        return Receipt.builder()
                .client(getClient())
                .company(getCompany())
                .items(items)
                .payments(payments)
                .total(item.getSum())
                .correction_info(null)
                .build();
    }

    private static Client getClient() {
        return Client.builder()
                .phone(RandomDataGeneratorUtil.generateNumber())
                .build();
    }

    private static Company getCompany() {
        return Company.builder()
                .sno(RandomDataGeneratorUtil.generateSNOForAtol())
                .build();
    }

    private static Item getItem() {
        Double price = RandomDataGeneratorUtil.generatePrice();
        Double quantity = RandomDataGeneratorUtil.generateWholeQuantity();
        Double sum = HelperUtil.round(price * quantity, 2);

        return Item.builder()
                .name(RandomDataGeneratorUtil.generateItemName())
                .price(price)
                .quantity(quantity)
                .measure(RandomDataGeneratorUtil.generateMeasureForAtol())
                .sum(sum)
                .payment_method(RandomDataGeneratorUtil.generatePaymentMethod().name().toLowerCase())
                .payment_object(RandomDataGeneratorUtil.generatePaymentObjectForAtol())
                .vat(getVat())
                .build();
    }

    private static Vat getVat() {
        return Vat.builder()
                .type(RandomDataGeneratorUtil.generateVatForAtol())
                .build();
    }

    private static Payment getPayment() {
        return Payment.builder()
                .type(RandomDataGeneratorUtil.generatePaymentsTypeForAtol())
                .sum(RandomDataGeneratorUtil.generatePrice())
                .build();
    }

    public static AgentInfo getAgentInfo() {
        ArrayList<String> types = new ArrayList<>(List.of(RandomDataGeneratorUtil.generateAgentType()));

        return AgentInfo.builder()
                .types(types)
                .build();
    }

    public static SupplierInfo getSupplierInfo() {
        return SupplierInfo.builder()
                .inn(RandomDataGeneratorUtil.generateIndividualInn())
                .name(RandomDataGeneratorUtil.generateCompanyName())
                .build();
    }
}
