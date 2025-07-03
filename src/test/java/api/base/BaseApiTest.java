package api.base;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.net.Socket;

abstract public class BaseApiTest {

	private static final Logger logger = LoggerFactory.getLogger(BaseApiTest.class);

	@BeforeEach
	@Description("Глобальная настройка RestAssured для отображения запросов в Charles Proxy и вывода логов в консоль")
	protected void setUp() {
		RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
		if (isCharlesRunning()) {
			RestAssured.proxy("localhost", 8888);
			RestAssured.useRelaxedHTTPSValidation(); // Для HTTPS
		}
	}

	private static boolean isCharlesRunning() {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress("localhost", 8888), 1000);
			logger.info("Charles is running");
			return true;
		} catch (Exception e) {
			logger.info("Charles isn't running");
			return false;
		}
	}
}
