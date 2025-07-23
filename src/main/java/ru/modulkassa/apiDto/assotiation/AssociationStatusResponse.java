package ru.modulkassa.apiDto.assotiation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssociationStatusResponse {

	private String status;
	private String dateTime;
}
