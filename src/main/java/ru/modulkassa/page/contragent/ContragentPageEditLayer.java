package ru.modulkassa.page.contragent;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.common.constants.ContragentStatus;
import ru.modulkassa.page.contragent.dto.UIContragentFormData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static org.assertj.core.api.Assertions.assertThat;

public class ContragentPageEditLayer extends ContragentPageAddLayer {

	private static final SelenideElement checkedSwitch = $x("//input[@type='radio' and @checked]");
	private static final ElementsCollection checkedRoles = $$x("//label[@data-checked='true']/span");
	private static final SelenideElement title = $x("//h1[text()='Редактирование контрагента']");

	private List<String> getRoles() {
		List<String> roles = new ArrayList<>();
		for (SelenideElement element : checkedRoles) {
			roles.add(element.getText());
		}

		return roles;
	}

	public ContragentPageEditLayer titleIsDisplayed() {
		assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public UIContragentFormData parseForm() {
		waitFor();
		List<String> roles = getRoles();
		String password = passwordField.exists() ? passwordField.getValue() : null;
		String position = positionField.exists() ? positionField.getValue() : null;
		String kpp = kppField.exists() ? kppField.getValue() : null;
		String address = addressField.exists() ? addressField.getValue() : null;
		String phone = phoneField.exists() ? phoneField.getValue() : null;
		String status = Objects.equals(checkedSwitch.getValue(), "off")
				? ContragentStatus.ACTIVE.getRuName() : ContragentStatus.INACTIVE.getRuName();

		return UIContragentFormData.builder()
				.role(roles)
				.name(ContragentPageAddLayer.nameField.shouldBe(Condition.visible).getValue())
				.inn(ContragentPageAddLayer.innField.shouldBe(Condition.visible).getValue())
				.status(status)
				.password(password)
				.position(position)
				.kpp(kpp)
				.address(address)
				.phone(phone)
				.build();
	}
}
