package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeviceParam {

    private String slotId;
}
