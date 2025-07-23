package ru.modulkassa.apiFixture;

import ru.modulkassa.apiDto.atol.AtolCredentialRequest;
import ru.modulkassa.apiDto.atol.AtolDocument;
import ru.modulkassa.apiDto.atol.Client;
import ru.modulkassa.apiDto.atol.Company;
import ru.modulkassa.apiDto.atol.Item;
import ru.modulkassa.apiDto.atol.Payment;
import ru.modulkassa.apiDto.atol.Receipt;
import ru.modulkassa.apiDto.atol.Vat;
import ru.modulkassa.apiDto.iShopDocument.AgentInfo;
import ru.modulkassa.apiDto.iShopDocument.CorrectionInfo;
import ru.modulkassa.apiDto.iShopDocument.SupplierInfo;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import java.util.ArrayList;
import java.util.List;

public class AtolDocumentFixture {

	public static AtolCredentialRequest getAtolCreds(User user) {
		return AtolCredentialRequest.builder()
				.login(user.getEmail())
				.pass(user.getPassword())
				.build();
	}

	public static AtolDocument getAtolChequeDocument() {
		return AtolDocument.builder()
				.timestamp(FakerDataGenerator.generateCurrentDateTime())
				.external_id(FakerDataGenerator.generateGUID())
				.receipt(getReceipt())
				.build();
	}

	public static AtolDocument getAtolV4ChequeDocument() {
		AtolDocument document = AtolDocument.builder()
				.timestamp(FakerDataGenerator.generateCurrentDateTime())
				.external_id(FakerDataGenerator.generateGUID())
				.receipt(getReceipt())
				.build();

		document.getReceipt().getItems()
				.forEach(x -> x.setPayment_object(FakerDataGenerator.generatePaymentObjectForAtolV4()));
		return document;
	}

	public static AtolDocument getAtolChequeCorrectionDocument() {
		AtolDocument document = getAtolChequeDocument();
		CorrectionInfo correctionInfo = IShopDocumentFixture.getCorrectionInfo();
		document.getReceipt().setCorrection_info(correctionInfo);
		return document;
	}

	private static Receipt getReceipt() {
		Item item = getItem();
		ArrayList<Item> items = new ArrayList<>(List.of(item));
		Payment payment = getPayment();
		payment.setSum(item.getSum());
		ArrayList<Payment> payments = new ArrayList<>(List.of(payment));

		return Receipt.builder()
				.client(getClient())
				.company(getCompany())
				.items(items)
				.payments(payments)
				.total(item.getSum())
				.correction_info(null)
				.build();
	}

	private static Client getClient() {
		return Client.builder()
				.phone(FakerDataGenerator.generateNumber())
				.build();
	}

	private static Company getCompany() {
		return Company.builder()
				.sno(FakerDataGenerator.generateSNOForAtol())
				.build();
	}

	private static Item getItem() {
		Double price = FakerDataGenerator.generatePrice();
		Double quantity = FakerDataGenerator.generateWholeQuantity();
		Double sum = Helper.round(price * quantity, 2);

		return Item.builder()
				.name(FakerDataGenerator.generateItemName())
				.price(price)
				.quantity(quantity)
				.measure(FakerDataGenerator.generateMeasureForAtol())
				.sum(sum)
				.payment_method(FakerDataGenerator.generatePaymentMethod().name().toLowerCase())
				.payment_object(FakerDataGenerator.generatePaymentObjectForAtolV5())
				.vat(getVat())
				.build();
	}

	private static Vat getVat() {
		return Vat.builder()
				.type(FakerDataGenerator.generateVatForAtol())
				.build();
	}

	private static Payment getPayment() {
		int type = FakerDataGenerator.generatePaymentsTypeForAtol();
		double sum = FakerDataGenerator.generatePrice();
		return Payment.builder()
				.type(type)
				.sum(sum)
				.build();
	}

	public static AgentInfo getAgentInfo() {
		String agentType = FakerDataGenerator.generateAgentType();
		ArrayList<String> types = new ArrayList<>();
		types.add(agentType);
		return AgentInfo.builder()
				.types(types)
				.build();
	}

	public static SupplierInfo getSupplierInfo() {
		return SupplierInfo.builder()
				.inn(FakerDataGenerator.generateIndividualInn())
				.name(FakerDataGenerator.generateCompanyName())
				.build();
	}
}
