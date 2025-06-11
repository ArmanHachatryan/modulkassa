package ui.base;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import ru.modulkassa.apiClient.UserApiClient;

abstract public class UserAdminStandartBaseUITest extends UserAdminBaseUITest {

	@Override
	@BeforeEach
	@Description("Присвоение пользователю тарифа Стандарт")
	public void setUp() {
		super.setUp();
		UserApiClient.giveUserTariffStandart(user, admin);
	}
}
