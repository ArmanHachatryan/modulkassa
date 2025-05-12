package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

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
    private ArrayList<String> roles;
    private String inn;
    private String kpp;
    private String address;
    private String phone;
    private String position;
}
