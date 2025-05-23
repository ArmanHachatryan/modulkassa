package ru.modulkassa.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgentInfo {

    private ArrayList<String> types;
    private String payingAgent;
    private String receivePaymentsOperator;
    private String moneyTransferOperator;
}
