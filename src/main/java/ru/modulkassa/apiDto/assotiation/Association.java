package ru.modulkassa.apiDto.assotiation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Association {

	private String password;
	private String userName;
	private String name;
	private String address;
}
