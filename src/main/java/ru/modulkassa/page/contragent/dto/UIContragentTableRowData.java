package ru.modulkassa.page.contragent.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UIContragentTableRowData {

	private String name;
	private String status;
	private List<String> role;
}
