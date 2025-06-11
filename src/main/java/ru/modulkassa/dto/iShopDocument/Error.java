package ru.modulkassa.dto.iShopDocument;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.modulkassa.deserializer.RejectedValueDeserializer;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Error {

	private String objectName;
	private String field;
	@JsonDeserialize(using = RejectedValueDeserializer.class)
	private RejectedValue rejectedValue;
	private String defaultMessage;
	private String code;
}
