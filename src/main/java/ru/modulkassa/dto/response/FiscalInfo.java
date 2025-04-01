package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FiscalInfo {

    private Integer shiftNumber;
    private Integer checkNumber;
    private String kktNumber;
    private String fnNumber;
    private Integer fnDocNumber;
    private Long fnDocMark;
    private String date;
    private Double sum;
    private String checkType;
    private String qr;
    private String ecrRegistrationNumber;
    private String ofdReceipt;
}
