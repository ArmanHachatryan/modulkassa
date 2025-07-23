package ru.modulkassa.page.contragent;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.SoftAssertions;
import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.page.BasePage;
import ru.modulkassa.page.contragent.dto.UIContragentFormData;

import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Selenide.$x;

public class ContragentPageAddLayer extends BasePage<ContragentPageAddLayer> {

	protected static final String rolesCheckBox = "//span[text()='%s']";
	private static final SelenideElement title = $x("//h1[text()='Добавление контрагента']");
	protected static final SelenideElement rolesTitle = $x("//span[text()='Роль контрагента']");
	protected static final SelenideElement dataTitle = $x("//span[text()='Данные контрагента']");
	protected static final SelenideElement nameDescription = $x("//div[contains(text(), 'Укажите')]");
	protected static final SelenideElement passwordDescription =
			$x("//div[text()='Если не хотите указывать пароль, оставьте это поле пустым']");
	protected static final SelenideElement nameField = $x("//div[text()='Наименование']/following-sibling::div/input");
	protected static final SelenideElement passwordField = $x("//div[text()='Пароль']/following-sibling::div/input");
	protected static final SelenideElement positionField = $x("//div[text()='Должность']/following-sibling::div/input");
	protected static final SelenideElement innField = $x("//div[text()='ИНН']/following-sibling::div/input");
	protected static final SelenideElement kppField = $x("//div[text()='КПП']/following-sibling::div/input");
	protected static final SelenideElement addressField = $x("//div[text()='Адрес']/following-sibling::div/input");
	protected static final SelenideElement phoneField = $x("//div[text()='Телефон']/following-sibling::div/input");
	protected static final SelenideElement saveButton = $x("//button[text()='Сохранить']");
	protected static final String statusButton = "//div[text()='Статус']/following-sibling::div//label[text()='%s']";

	public ContragentPageAddLayer inputNameField(String contragentName) {
		ContragentPageAddLayer.nameField.setValue(contragentName);
		return this;
	}

	public ContragentPageAddLayer inputPasswordField(String password) {
		ContragentPageAddLayer.passwordField.setValue(password);
		return this;
	}

	public ContragentPageAddLayer inputPositionField(String position) {
		ContragentPageAddLayer.positionField.setValue(position);
		return this;
	}

	public ContragentPageAddLayer inputINNField(String INN) {
		ContragentPageAddLayer.innField.setValue(INN);
		return this;
	}

	public ContragentPageAddLayer inputKPPField(String kpp) {
		ContragentPageAddLayer.kppField.setValue(kpp);
		return this;
	}

	public ContragentPageAddLayer inputAddressField(String address) {
		ContragentPageAddLayer.addressField.setValue(address);
		return this;
	}

	public ContragentPageAddLayer inputPhoneField(String phone) {
		ContragentPageAddLayer.phoneField.setValue(phone);
		return this;
	}

	public ContragentPageAddLayer chooseStatus(String status) {
		$x(String.format(statusButton, status)).click();
		return this;
	}

	public ContragentPage clickSaveButton() {
		ContragentPageAddLayer.saveButton.click();
		return new ContragentPage();
	}


	public ContragentPageAddLayer chooseContragentRole(List<String> contragentRoles) {
		contragentRoles.stream()
				.map(x -> $x(String.format(ContragentPageAddLayer.rolesCheckBox, x)))
				.forEach(x -> x.shouldBe(Condition.interactable).click());
		return this;
	}

	public ContragentPageAddLayer chooseContragentRole(ContragentRole... contragentRoles) {
		Arrays.stream(contragentRoles)
				.map(x -> $x(String.format(ContragentPageAddLayer.rolesCheckBox, x.getRuName())))
				.forEach(x -> x.shouldBe(Condition.interactable).click());
		return this;
	}


	public ContragentPageAddLayer checkAddLayerText() {
		SoftAssertions.assertSoftly(softly -> {
			softly.assertThat(ContragentPageAddLayer.title.shouldBe(Condition.visible).isDisplayed()).isTrue();
			softly.assertThat(ContragentPageAddLayer.rolesTitle.shouldBe(Condition.visible).isDisplayed()).isTrue();
			softly.assertThat(ContragentPageAddLayer.dataTitle.shouldBe(Condition.visible).isDisplayed()).isTrue();
			softly.assertThat(ContragentPageAddLayer.nameDescription.shouldBe(Condition.visible).isDisplayed()).isTrue();
			softly.assertThat(ContragentPageAddLayer.nameDescription.getText()).isEqualTo(
					"Укажите реальные имя и фамилию — будут выводиться на чеке в графе «Кассир»");
			softly.assertThat(ContragentPageAddLayer.passwordDescription.shouldBe(Condition.visible).isDisplayed()).isTrue();
		});
		return this;
	}

	public ContragentPageAddLayer fillForm(UIContragentFormData contragentFormData) {
		chooseContragentRole(contragentFormData.getRole());
		inputNameField(contragentFormData.getName());
		inputPasswordField(contragentFormData.getPassword());
		inputPositionField(contragentFormData.getPosition());
		inputINNField(contragentFormData.getInn());
		chooseStatus(contragentFormData.getStatus());
		inputKPPField(contragentFormData.getKpp());
		inputAddressField(contragentFormData.getAddress());
		inputPhoneField(contragentFormData.getPhone());
		return this;
	}

	public SelenideElement getPasswordField() {
		return passwordField;
	}

	public SelenideElement getPositionField() {
		return positionField;
	}

	public SelenideElement getKppField() {
		return kppField;
	}

	public SelenideElement getAddressField() {
		return addressField;
	}

	public SelenideElement getPhoneField() {
		return phoneField;
	}
}
