package ru.modulkassa.util;

import ru.modulkassa.common.api.*;
import ru.modulkassa.dto.request.*;

public class DTODataGeneratorUtil {

    public static UserDTO getRandomUserDTO() {
        return UserDTO.builder()
                .email(FakerUtil.generateRandomEmail())
                .password(FakerUtil.generateRandomPassword())
                .phone(FakerUtil.generateRandomPhoneNumber())
                .userName(FakerUtil.generateRandomUserFullName())
                .userCompanyName(FakerUtil.generateRandomCompanyName())
                .build();
    }

    public static RetailPointDTO getRandomRetailPointDTO() {
        return RetailPointDTO.builder()
                .inn(FakerUtil.generateRandomLegalInn())
                .id(FakerUtil.generateRandomUUID())
                .address(FakerUtil.generateRandomAddress())
                .name(FakerUtil.generateRandomCompanyName())
                .phone(FakerUtil.generateRandomPhoneNumber())
                .settings(getRandomSettingsDTO())
                .build();
    }

    public static SettingsDTO getRandomSettingsDTO() {
        return SettingsDTO.builder()
                .defaultVatTag(FakerUtil.generateRandomEnumValue(VatTag.class).getValue())
                .build();
    }

    public static TariffDTO getTariffDTO(Tariff tariff) {
        return TariffDTO.builder()
                .name(tariff.getName())
                .build();
    }

    public static PosLinkTokenDto getRandomPosLinkTokenDTO() {
        return PosLinkTokenDto.builder()
                .posLinkToken(FakerUtil.generateRandomPosLinkToken())
                .build();
    }

    public static KKMDTO getKKMDTO(String serialNo, String slotId) {
        DeviceParamDTO deviceParamDTO = getDeviceParamDTO(slotId);

        return KKMDTO.builder()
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
                .deviceParamDTO(deviceParamDTO)
                .build();
    }

    private static DeviceParamDTO getDeviceParamDTO(String slotId) {
        return DeviceParamDTO.builder()
                .slotId(slotId)
                .build();
    }

    public static DocumentDTO getRandomCheckDTO() {
        String docType = FakerUtil.generateRandomEnumValue(CheckDocType.class).getName();
        String taxMode = FakerUtil.generateRandomEnumValue(TaxMode.class).getName();

        return DocumentDTO.builder()
                .id(FakerUtil.generateRandomUUID())
                .docNum(FakerUtil.generateRandomUUID())
                .docType(docType)
                .checkoutDateTime(FakerUtil.generateCurrentIsoTimestamp())
                .email(FakerUtil.generateRandomEmail())
                .printReceipt(FakerUtil.generateRandomBoolean())
                .cashierName(FakerUtil.generateRandomUserFullName())
                .taxMode(taxMode)
                .build();
    }

    public static DocumentDTO getRandomCheckCorrectionDTO() {
        String docType = FakerUtil.generateRandomEnumValue(CheckCorrectionDocType.class).getName();

        DocumentDTO documentDTO = getRandomCheckDTO();
        documentDTO.setDocType(docType);
        documentDTO.setCorrectionInfo(getRandomCorrectionInfoDTO());

        return documentDTO;
    }

    private static CorrectionInfoDTO getRandomCorrectionInfoDTO() {
        String reason = FakerUtil.generateRandomEnumValue(Reason.class).getName();

        return CorrectionInfoDTO.builder()
                .documentDate(FakerUtil.generateCurrentIsoTimestamp())
                .documentNum(FakerUtil.generateRandomUUID())
                .reason(reason)
                .fiscalSign(FakerUtil.generateRandomUUID())
                .build();
    }
}
