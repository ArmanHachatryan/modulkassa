package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeviceParamDTO {

    private String slotId;
}
