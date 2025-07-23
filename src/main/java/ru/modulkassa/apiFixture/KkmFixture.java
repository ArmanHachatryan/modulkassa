package ru.modulkassa.apiFixture;

import ru.modulkassa.apiDto.kkm.DeviceParam;
import ru.modulkassa.apiDto.kkm.KKMInfo;

public class KkmFixture {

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
}
