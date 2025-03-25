package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KKMDTO {

    private String modelName;
    private String serialNo;
    private String deviceId;
    private boolean fiscalled;
    private boolean withOFD;
    private int shiftNum;
    private String fnVersion;
    private String fnSoftware;
    private String firmwareVersion;
    private String factoryNo;
    private String model;
    private String softwarePlatform;
    private String softwareVersion;
    private DeviceParamDTO deviceParamDTO;
}

