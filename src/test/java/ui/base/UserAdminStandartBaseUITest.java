package ui.base;

import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;
import static ru.modulkassa.common.api.Tariff.STANDART;
import static ru.modulkassa.service.ApiClientService.changeUserTariff;
import static ru.modulkassa.util.DTODataGeneratorUtil.getTariffDTO;

abstract public class UserAdminStandartBaseUITest extends UserAdminBaseUITest {

    private final Logger logger = LoggerFactory.getLogger(UserAdminStandartBaseUITest.class);

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        changeUserTariff(getTariffDTO(STANDART), user, admin, SUCCESS);
        logger.info("For user=" +  user.getEmail() + " change tariff to " + STANDART);
    }
}
