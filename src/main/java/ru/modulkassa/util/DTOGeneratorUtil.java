package ru.modulkassa.util;

import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.CorrectionInfo;
import ru.modulkassa.dto.InventPosition;
import ru.modulkassa.dto.MoneyPosition;
import ru.modulkassa.dto.request.*;

import java.util.ArrayList;

public class DTOGeneratorUtil {

    public static User getRandomUserDTO() {
        return User.builder()
                .email(FakerUtil.generateRandomEmail())
                .password(FakerUtil.generateRandomPassword())
                .phone(FakerUtil.generateRandomPhoneNumber())
                .userName(FakerUtil.generateRandomUserFullName())
                .userCompanyName(FakerUtil.generateRandomCompanyName())
                .build();
    }

    public static RetailPoint getRandomRetailPointDTO() {
        return RetailPoint.builder()
                .inn(FakerUtil.generateRandomLegalInn())
                .id(FakerUtil.generateRandomUUID())
                .address(FakerUtil.generateRandomAddress())
                .name(FakerUtil.generateRandomCompanyName())
                .phone(FakerUtil.generateRandomPhoneNumber())
                .settings(getRandomSettingsDTO())
                .build();
    }

    private static Settings getRandomSettingsDTO() {
        return Settings.builder()
                .defaultVatTag(FakerUtil.generateRandomEnumValue(VatTag.class).getValue())
                .build();
    }

    public static TariffInfo getTariffDTO(Tariff tariff) {
        return TariffInfo.builder()
                .name(tariff.getName())
                .build();
    }

    public static PosLinkToken getRandomPosLinkTokenDTO() {
        return PosLinkToken.builder()
                .posLinkToken(FakerUtil.generateRandomPosLinkToken())
                .build();
    }

    public static KKMInfo getKKMDTO(String serialNo, String slotId) {

        DeviceParam deviceParamDTO = getDeviceParamDTO(slotId);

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

    private static DeviceParam getDeviceParamDTO(String slotId) {
        return DeviceParam.builder()
                .slotId(slotId)
                .build();
    }

    public static IShopDocument getRandomCheckDTO() {
        String docType = FakerUtil.generateRandomEnumValue(CheckDocType.class).name();
        String taxMode = FakerUtil.generateRandomEnumValue(TaxMode.class).name();

        ArrayList<InventPosition> inventPositionsArray = getRandomInventPositionList();
        ArrayList<MoneyPosition> moneyPositionArrayList = getRandomMoneyPositionArrayList(inventPositionsArray);

        return IShopDocument.builder()
                .id(FakerUtil.generateRandomUUID())
                .docNum(FakerUtil.generateRandomUUID())
                .docType(docType)
                .checkoutDateTime(FakerUtil.generateCurrentIsoTimestamp())
                .email(FakerUtil.generateRandomEmail())
                .printReceipt(FakerUtil.generateRandomBoolean())
                .cashierName(FakerUtil.generateRandomUserFullName())
                .taxMode(taxMode)
                .inventPositions(inventPositionsArray)
                .moneyPositions(moneyPositionArrayList)
                .build();
    }

    public static IShopDocument getRandomCheckCorrectionDTO() {
        String docType = FakerUtil.generateRandomEnumValue(CheckCorrectionDocType.class).name();

        IShopDocument IShopDocument = getRandomCheckDTO();
        IShopDocument.setDocType(docType);
        IShopDocument.setCorrectionInfo(getRandomCorrectionInfoDTO());

        return IShopDocument;
    }

    private static CorrectionInfo getRandomCorrectionInfoDTO() {
        String reason = FakerUtil.generateRandomEnumValue(Reason.class).name();
        String fiscalSign = FakerUtil.generateRandomBoolean() ? FakerUtil.generateRandomDocumentNum() : null;

        return CorrectionInfo.builder()
                .documentDate(FakerUtil.generateCurrentIsoTimestamp())
                .documentNum(FakerUtil.generateRandomDocumentNum())
                .reason(reason)
                .fiscalSign(fiscalSign)
                .build();
    }

    private static InventPosition getRandomInventPosition() {

        return InventPosition.builder()
                .barcode(FakerUtil.generateRandomBarcode())
                .name(FakerUtil.generateRandomItemName())
                .measure(FakerUtil.generateRandomEnumValue(Measure.class).name())
                .price(FakerUtil.generateRandomPrice())
                .quantity(FakerUtil.generateRandomQuantityBetween1_11())
                .vatTag(FakerUtil.generateRandomEnumValue(VatTag.class).getValue())
                .paymentObject(FakerUtil.generateRandomEnumValue(PaymentObject.class).name())
                .paymentMethod(FakerUtil.generateRandomEnumValue(PaymentMethod.class).name())
                .build();
    }

    private static ArrayList<InventPosition> getRandomInventPositionList() {
        ArrayList<InventPosition> inventPositionArrayList = new ArrayList<>();
        for (int i = 0; i < FakerUtil.generateRandomQuantityBetween1_11(); i++) {
            inventPositionArrayList.add(getRandomInventPosition());
        }
        return inventPositionArrayList;
    }

    private static ArrayList<MoneyPosition> getRandomMoneyPositionArrayList(ArrayList<InventPosition> inventPositionArray) {
        ArrayList<MoneyPosition> moneyPositionArrayList = new ArrayList<>();
        double sum = 0.0;
        for (var inventPosition : inventPositionArray) {
            sum += inventPosition.getPrice() * inventPosition.getQuantity();
        }
        sum = HelperUtil.round(sum, 2);

        MoneyPosition moneyPosition = MoneyPosition.builder()
                .sum(sum)
                .paymentType(FakerUtil.generateRandomEnumValue(PaymentType.class).name())
                .build();

        moneyPositionArrayList.add(moneyPosition);
        return moneyPositionArrayList;
    }

    public static IShopDocument getRandomIShopDocument() {
        return FakerUtil.generateRandomBoolean() ? getRandomCheckDTO() : getRandomCheckCorrectionDTO();
    }
}
