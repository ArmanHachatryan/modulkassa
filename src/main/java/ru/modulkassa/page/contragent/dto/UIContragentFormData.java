package ru.modulkassa.page.contragent.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UIContragentFormData {

	private List<String> role;
	private String name;
	private String password;
	private String position;
	private String inn;
	private String status;
	private String kpp;
	private String address;
	private String phone;
}
