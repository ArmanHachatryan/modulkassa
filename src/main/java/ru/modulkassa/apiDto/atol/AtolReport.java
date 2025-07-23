package ru.modulkassa.apiDto.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtolReport {

	private String uuid;
	private String timestamp;
	private String status;
	private Payload payload;
	private AtolReportError error;
	private String group_code;
	private String daemon_code;
	private String device_code;
}
