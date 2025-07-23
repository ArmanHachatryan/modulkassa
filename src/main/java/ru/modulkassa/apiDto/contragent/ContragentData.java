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
public class ContragentData {

	private String code;
	private String name;
	private String login;
	private String netMonetCode;
	private String role;
	private String password;
	private String barcode;
	private Integer locked;
	private List<String> roles;
	private String inn;
	private String kpp;
	private String address;
	private String phone;
	private String position;
}
