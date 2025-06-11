package ru.modulkassa.dtoFront.contragent;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ContragentFormData {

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
