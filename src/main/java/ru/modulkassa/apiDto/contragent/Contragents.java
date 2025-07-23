package ru.modulkassa.apiDto.contragent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Contragents {

	private List<ContragentData> data;
	private Integer pos;
	private Integer total_count;
}
