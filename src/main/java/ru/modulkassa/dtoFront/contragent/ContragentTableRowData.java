package ru.modulkassa.dtoFront.contragent;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ContragentTableRowData {

	private String name;
	private String status;
	private List<String> role;
}
