package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgentInfo {

	private List<String> types;
	private String payingAgent;
	private String receivePaymentsOperator;
	private String moneyTransferOperator;
}
