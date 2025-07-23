package ru.modulkassa.util;

import net.datafaker.Faker;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiFixture.IShopDocumentFixture;
import ru.modulkassa.common.constants.AgentType;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.common.constants.ContragentStatus;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.FileExtension;
import ru.modulkassa.common.constants.Measure;
import ru.modulkassa.common.constants.PaymentMethod;
import ru.modulkassa.common.constants.PaymentObject;
import ru.modulkassa.common.constants.PaymentType;
import ru.modulkassa.common.constants.Reason;
import ru.modulkassa.common.constants.TaxMode;
import ru.modulkassa.common.constants.VatTag;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public class FakerDataGenerator {

	private static final Faker faker_en = new Faker(new Locale("en"));
	private static final Faker faker_ru = new Faker(new Locale("ru"));
	private static final String SPECIAL_CHARS = "!@#$%^&*";

	public static String generatePassword() {
		StringBuilder password = new StringBuilder();
		List<String> stringList = new ArrayList<>();

		Collections.addAll(
				stringList,
				faker_en.regexify("[a-z]"),
				faker_en.regexify("[A-Z]"),
				faker_en.regexify("[0-9]"),
				String.valueOf(SPECIAL_CHARS.charAt(faker_en.random().nextInt(SPECIAL_CHARS.length()))),
				faker_en.regexify("[a-zA-Z0-9" + Pattern.quote(SPECIAL_CHARS) + "]{4,10}")
		);
		Collections.shuffle(stringList);
		stringList.forEach(password::append);
		return password.toString();
	}

	public static String generateEmail() {
		return faker_en.internet().emailAddress();
	}

	public static String generateNumber() {
		String prefix = faker_en.bool().bool() ? "+7" : "8";
		return generateNumber(prefix);
	}

	public static String generateNumber(String prefix) {
		String number = faker_en.number().digits(10);
		return prefix + number;
	}

	public static String generateUserFullName() {
		return generateUserFirstName() + " " + generateUserLastName();
	}

	public static String generateUserFirstName() {
		return faker_ru.name().malefirstName();
	}

	public static String generateUserLastName() {
		return faker_ru.name().lastName();
	}

	public static String generateCompanyName() {
		return faker_en.company().name();
	}

	public static boolean generateBoolean() {
		return faker_en.bool().bool();
	}

	public static <T extends Enum<?>> T generateEnumValue(Class<T> enumClass) {
		List<T> values = List.of(enumClass.getEnumConstants());
		return values.get(faker_en.random().nextInt(values.size()));
	}

	public static TaxMode generateTaxMode() {
		return generateEnumValue(TaxMode.class);
	}

	public static PaymentType generatePaymentType() {
		return generateEnumValue(PaymentType.class);
	}

	public static PaymentMethod generatePaymentMethod() {
		return generateEnumValue(PaymentMethod.class);
	}

	public static Reason generateReason() {
		return generateEnumValue(Reason.class);
	}

	public static String generatePosition() {
		return generateEnumValue(ContragentRole.class).getRuName();
	}

	// Генерация ИНН Юр. лица
	public static String generateLegalInn() {
		int[] weights = {2, 4, 10, 3, 5, 9, 4, 6, 8};
		String base = faker_ru.number().digits(9);
		int controlDigit = calculateControlDigit(base, weights);
		return base + controlDigit;
	}

	// Генерация ИНН Физ. лица
	public static String generateIndividualInn() {
		String base = faker_ru.number().digits(10);
		int controlDigit1 = calculateControlDigit(base, new int[]{7, 2, 4, 10, 3, 5, 9, 4, 6, 8});
		String baseWithCd1 = base + controlDigit1;
		int controlDigit2 = calculateControlDigit(baseWithCd1, new int[]{3, 7, 2, 4, 10, 3, 5, 9, 4, 6, 8});
		return baseWithCd1 + controlDigit2;
	}

	// Подсчет контрольной цифры для ИНН
	private static int calculateControlDigit(String base, int[] weights) {
		int sum = 0;
		for (int i = 0; i < weights.length; i++) {
			sum += (base.charAt(i) - '0') * weights[i];
		}
		return (sum % 11) % 10;
	}

	public static String generateGUID() {
		return UUID.randomUUID().toString();
	}

	public static String generateAddress() {
		String region = generateAddressState();
		String city = faker_ru.address().city();
		String street = faker_ru.address().streetName();
		String buildingNumber = faker_ru.address().buildingNumber();

		return String.format("%s, г %s, ул %s, д %s", region, city, street, buildingNumber);
	}

	public static String generateAddressState() {
		return faker_ru.address().state();
	}

	public static Integer generatePosLinkToken() {
		return Integer.parseInt(faker_ru.regexify("[1-9]{8,8}"));
	}

	public static String generateCurrentIsoTimestamp() {
		return DateTimeFormatter.ISO_INSTANT.format(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
	}

	public static String generateDocumentDate() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
		return LocalDate.now().format(formatter);
	}

	public static String generateBarcode() {
		return faker_en.number().digits(10);
	}

	public static String generateDocumentNum() {
		return faker_en.regexify("[1-9]{1,16}");
	}

	public static String generateFiscalSign() {
		return generateDocumentNum();
	}

	public static String generateItemName() {
		return faker_ru.commerce().productName();
	}

	public static Double generatePrice() {
		String priceStr = faker_ru.commerce().price().replace(',', '.');
		return Helper.round(Double.parseDouble(priceStr), 2);
	}

	public static Double generateWholeQuantity() {
		return (double) generateIntegerBetween(1, 10);
	}

	public static Integer generateDigit() {
		return generateIntegerBetween(1, 9);
	}

	public static Integer generatePaymentsTypeForAtol() {
		return generateIntegerBetween(0, 9);
	}

	private static Integer generateIntegerBetween(int min, int max) {
		return faker_en.random().nextInt(min, max);
	}

	public static String generateDiscountSize() {
		double result = faker_en.random().nextDouble(0.01, 100.00);
		return String.valueOf(Math.round(result * 100.0) / 100.0);
	}

	public static String generateDiscountName() {
		return faker_ru.commerce().brand() + " " + faker_ru.random().nextInt(0, 10_000);
	}

	public static String generateContragentPassword() {
		return faker_en.regexify("[0-9]{4}");
	}

	public static String generateKPP() {
		int region = faker_ru.random().nextInt(99) + 1;
		String regionStr = String.format("%02d", region);
		int inspectorate = faker_ru.random().nextInt(99) + 1;
		String inspStr = String.format("%02d", inspectorate);
		String reason = "001";
		return regionStr + inspStr + "00" + reason;
	}

	public static String generateCurrentDateTime() {
		LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
		return now.format(formatter);
	}

	public static String generateCurrentDate() {
		String dateTime = generateCurrentDateTime();
		return dateTime.split(" ")[0];
	}

	public static String generateSNOForAtol() {
		return generateEnumValue(TaxMode.class).getAtol();
	}

	public static Integer generateMeasureForAtol() {
		return generateEnumValue(Measure.class).getAtol();
	}

	public static Integer generatePaymentObjectForAtolV5() {
		return generateEnumValue(PaymentObject.class).getAtolV5();
	}

	public static String generatePaymentObjectForAtolV4() {
		return generateEnumValue(PaymentObject.class).name().toLowerCase();
	}

	public static String generateVatForAtol() {
		return generateEnumValue(VatTag.class).getAtol();
	}

	public static String generateAgentType() {
		return generateEnumValue(AgentType.class).name().toLowerCase();
	}

	public static DocType generateChequeDocType() {
		List<DocType> cheque = new ArrayList<>();
		Collections.addAll(cheque, DocType.SALE, DocType.BUY, DocType.RETURN, DocType.BUY_RETURN);
		int randomInt = generateIntegerBetween(0, 3);
		return cheque.get(randomInt);
	}

	public static DocType generateChequeCorrectionDocType() {
		List<DocType> cheque = new ArrayList<>();
		Collections.addAll(cheque, DocType.SALE_CORRECTION, DocType.BUY_CORRECTION,
				DocType.BUY_RETURN_CORRECTION, DocType.SALE_RETURN_CORRECTION);

		int randomInt = generateIntegerBetween(0, 3);
		return cheque.get(randomInt);
	}

	public static IShopDocumentRequest generateSomeIShopDocument() {
		return faker_en.random().nextBoolean()
				? IShopDocumentFixture.getIShopDocumentCheque()
				: IShopDocumentFixture.getIShopDocumentChequeCorrection();
	}

	public static String generateContragentStatus() {
		return generateEnumValue(ContragentStatus.class).getRuName();
	}

	public static FileExtension getRandomFileExtension() {
		return generateEnumValue(FileExtension.class);
	}

}

