package com.example.tests;

import com.example.DriveManager;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class UiTest {
    private WebDriver driver;
    private static final String MTS_URL = "https://mts.by/";
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = DriveManager.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get(MTS_URL);
        closeCookieBannerIfPresent();
    }

    @AfterEach
    void tearDown() {
        DriveManager.quitDriver();
    }

    private void closeCookieBannerIfPresent() {
        try {
            WebDriverWait bannerWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            WebElement cookieBanner = bannerWait.until(
                    (ExpectedConditions.visibilityOfElementLocated(By.className("cookie__wrapper"))));

            System.out.println("Баннер с куки обнаружен, пытаюсь закрыть...");

            WebElement closeButton = cookieBanner.findElement
                    (By.xpath(".//button[contains(text(), 'Принять')]"));
            closeButton.click();

            bannerWait.until(ExpectedConditions.invisibilityOf(cookieBanner));
            System.out.println("Баннер с куки закрыт.");
        } catch (TimeoutException | NoSuchElementException e) {
            System.out.println("Баннер с куки не найден — продолжаем тест.");
        }
            }

    @Test
    void checkPaymentBlockTitle() {
        final String EXPECTED_BLOCK_TITLE = "Онлайн пополнение без комиссии";
        By blockTitleLocator = By.xpath("//h2[contains(., 'Онлайн пополнение без комиссии')]");

        WebElement blockTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(blockTitleLocator));
        String actualTitle = blockTitle.getText().replaceAll("\\s+", " ").trim();

        assertEquals(EXPECTED_BLOCK_TITLE, actualTitle,
                "Название блока не соответствует ожидаемому. Ожидалось: '" + EXPECTED_BLOCK_TITLE + "', найдено: '" + actualTitle + "'");
    }

    @Test
    void checkPaymentLogos() {
        String[] expectedLogos = {"Visa", "Mastercard", "Белкарт", "Мир"};

        By[] logoLocators = {
                By.cssSelector(".payment-logos img"),
                By.cssSelector(".payment-methods .logo"),
                By.cssSelector(".payment-system-logo"),
                By.xpath("//img[contains(@src, 'visa') or contains(@alt, 'Visa')]"),
                By.xpath("//img[contains(@src, 'mastercard') or contains(@alt, 'Mastercard')]"),
                By.xpath("//img[contains(@src, 'belkart') or contains(@alt, 'Белкарт')]"),
                By.xpath("//img[contains(@src, 'mir') or contains(@alt, 'Мир')]")
        };


        WebElement logosContainer = null;
        for (By locator : logoLocators) {
            try {
                logosContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                break;
            } catch (org.openqa.selenium.TimeoutException e) {
                continue;
            }
        }

        assertNotNull(logosContainer, "Не удалось найти контейнер с логотипами платёжных систем");

        java.util.List<WebElement> logos = driver.findElements(By.cssSelector("img, svg"));
        logos.removeIf(logo -> !logo.isDisplayed());


        assertTrue(logos.size() >= expectedLogos.length,
                "Найдено меньше логотипов, чем ожидалось. Ожидалось минимум " + expectedLogos.length + ", найдено: " + logos.size());

        for (String logoName : expectedLogos) {
            boolean found = logos.stream().anyMatch(logo -> {
                String alt = logo.getAttribute("alt");
                String title = logo.getAttribute("title");
                String ariaLabel = logo.getAttribute("aria-label");
                String src = logo.getAttribute("src");

                return (alt != null && alt.contains(logoName)) ||
                        (title != null && title.contains(logoName)) ||
                        (ariaLabel != null && ariaLabel.contains(logoName)) ||
                        (src != null && src.toLowerCase().contains(logoName.toLowerCase()));
            });
            assertTrue(found, "Логотип '" + logoName + "' не найден на странице");
        }
    }
    @Test
    void checkMoreInfoLinkFunctionality() {
        By linkLocator = By.xpath("//*[@id='pay-section']//a[contains(text(), 'Подробнее')]");

        String originalUrl = driver.getCurrentUrl();

        try {
            WebElement link = wait.until(ExpectedConditions.visibilityOfElementLocated(linkLocator));

            ((JavascriptExecutor) driver).executeScript(
                    ("arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});"), link);
            Thread.sleep(1000); // Пауза для стабилизации после прокрутки

            link.click();
            System.out.println("Клик по ссылке «Подробнее о сервисе» выполнен.");

            WebDriverWait longerWait = new WebDriverWait(driver, Duration.ofSeconds(60));
            longerWait.until(driver1 -> !driver1.getCurrentUrl().equals(originalUrl));

            String currentUrl = driver.getCurrentUrl();

            assertNotEquals(originalUrl, currentUrl,
                    "Ссылка не работает: страница не изменилась после клика");

            System.out.println("Текущий URL: " + currentUrl);
            System.out.println("Тест пройден: ссылка «Подробнее о сервисе» работает корректно.");
        } catch (TimeoutException e) {
            takeScreenshot("error_link_not_found");
            throw new AssertionError(
                    ("Ссылка «Подробнее о сервисе» не найдена в течение 30 секунд. Проверьте: \n" +
                            "1. Видимость элемента (не перекрыт ли баннером?)\n" +
                            "2. Корректность XPath: " + linkLocator + "\n" +
                            "3. Наличие элемента в iframe"), e);
        } catch (Exception e) {
            takeScreenshot("error_test_execution");
            throw new AssertionError("Ошибка при выполнении теста: " + e.getMessage(), e);
        }
    }

    private void assertNotEquals(String expected, String actual, String message) {
        if (expected.equals(actual)) {
            throw new AssertionError(message);
        }
    }

    private void takeScreenshot(String fileName) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshot, new File(fileName + ".png"));
            System.out.println("Скриншот сохранён: " + fileName + ".png");
        } catch (IOException ioe) {
            System.err.println("Не удалось создать скриншот: " + ioe.getMessage());
        }
    }
    }