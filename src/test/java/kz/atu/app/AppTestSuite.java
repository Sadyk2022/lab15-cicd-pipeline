package kz.atu.app;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@Epic("CI/CD Лабораторная работа №15")
@Feature("Расчёт заказа и проверка веб-интерфейса")
public class AppTestSuite {

    private OrderCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new OrderCalculator();
    }

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("[P1 Smoke] Базовый расчёт стоимости без промокода")
    void testBaseCalculation() {
        assertEquals(300.0, calculator.calculateTotal(100.0, 3, null));
    }

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("[P1 Smoke] Применение студенческого промокода ATU10")
    void testStudentPromo() {
        assertEquals(450.0, calculator.calculateTotal(250.0, 2, "ATU10"));
    }

    @Test
    @Tag("regression")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("[P2 Regression] Применение VIP20 и проверка бесплатной доставки")
    void testVipAndShipping() {
        double total = calculator.calculateTotal(500.0, 3, "VIP20");
        assertEquals(1200.0, total);
        assertTrue(calculator.isEligibleForFreeShipping(total));
        assertFalse(calculator.isEligibleForFreeShipping(200.0));
    }

    @Test
    @Tag("regression")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("[P2 Regression] Валидация отрицательной цены")
    void testInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateTotal(-10.0, 1, null));
    }

    @Test
    @Tag("regression")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("[P2 UI Selenium] Проверка страницы через удалённый Selenium Chrome")
    void testRemoteSeleniumUi() throws Exception {
        String gridUrl = System.getProperty("selenium.url", "http://selenium-chrome:4444/wd/hub");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");

        WebDriver driver = new RemoteWebDriver(new URL(gridUrl), options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://example.com");
            String heading = driver.findElement(By.tagName("h1")).getText();
            assertEquals("Example Domain", heading);
        } finally {
            driver.quit();
        }
    }
}
