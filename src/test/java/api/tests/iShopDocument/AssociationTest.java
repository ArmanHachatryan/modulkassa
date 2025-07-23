package api.tests.iShopDocument;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AssociationApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.assotiation.AssociationStatusResponse;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.FnState;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.TextMessage;
import ru.modulkassa.util.Helper;
import ui.base.UserBaseUITest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тестирование подключение ассоциации
 */
public class AssociationTest extends UserBaseUITest {

	protected RetailPoint retailPoint;
	protected Association association;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.EMPTY, retailPoint);
		association = AssociationApiClient.createAssociationForRetailPoint(user, retailPoint);
	}

	@Test
	@Description("Проверка ответа от сервера при создании ассоциации для точки продаж")
	public void createAssociationForRetailPointTest() {
		assertThat(association.getName()).isEqualTo(retailPoint.getName());
		assertThat(association.getAddress()).isEqualTo(retailPoint.getAddress());
		assertThat(association.getUserName())
				.overridingErrorMessage("Username был пуст")
				.isNotEmpty()
				.isNotNull();

		assertThat(association.getPassword())
				.overridingErrorMessage("Password был пуст")
				.isNotEmpty()
				.isNotNull();
	}

	@Test
	@Description("Проверка получения успешного ответа от сервера при получении статуса ассоциации")
	public void getAssociationSuccessStatusTest() {
		AssociationStatusResponse response = AssociationApiClient.getAssociationStatus(association);

		assertThat(response.getStatus()).isEqualTo(FnState.ASSOCIATED.name());
		assertThat(Helper.isValidTimestampFormat(response.getDateTime()))
				.overridingErrorMessage(TextMessage.TIMESTAMP_PATTERN + response.getDateTime())
				.isTrue();
	}
}
