package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KKMInfo {

    private String modelName;
    private String serialNo;
    private String deviceId;
    private Boolean fiscalled;
    private Boolean withOFD;
    private Integer shiftNum;
    private String fnVersion;
    private String fnSoftware;
    private String firmwareVersion;
    private String factoryNo;
    private String model;
    private String softwarePlatform;
    private String softwareVersion;
    private DeviceParam deviceParam;
}

