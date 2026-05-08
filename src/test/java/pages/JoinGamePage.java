package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class JoinGamePage {

    private final SelenideElement title = $("#title .bigTitle");
    private final SelenideElement battlefieldWrapper = $("#battlefieldWrapper");
    private final SelenideElement randomFillButton = $("#btnFill");
    private final SelenideElement resetFieldButton = $("#btnReset");
    private final SelenideElement joinGameButton = $("#btnJoin");
    private final SelenideElement toLobbyButton = $("#toLobby");

    // Скрытые поля с конфигурацией игры
    private final SelenideElement fieldSizeInput = $("#fieldSize");
    private final SelenideElement shipsInput = $("#ships");

    @Step("Ожидать загрузки страницы присоединения к игре")
    public JoinGamePage waitForPageLoad() {
        title.shouldBe(visible);
        battlefieldWrapper.shouldBe(visible);
        return this;
    }

    @Step("Получить имя создателя игры из заголовка")
    public String getGameCreatorName() {
        String titleText = title.shouldBe(visible).innerText();

        // Ожидаем заголовок вида: "Присоединение к игре с PavelPirato"
        if (titleText.contains("с")) {
            return titleText.substring(titleText.lastIndexOf(" ") + 1).trim();
        }
        return titleText;
    }

    @Step("Получить размер поля")
    public int getFieldSize() {
        String value = fieldSizeInput.shouldBe(visible).getValue();
        return Integer.parseInt(value);
    }

    @Step("Получить конфигурацию кораблей")
    public String getShipsConfig() {
        return shipsInput.shouldBe(visible).getValue();
    }

    @Step("Выполнить автоматическую расстановку кораблей")
    public JoinGamePage autoPlaceShips() {
        randomFillButton.shouldBe(visible).click();
        waitForJoinButtonEnabled();
        return this;
    }

    @Step("Очистить поле")
    public JoinGamePage clearField() {
        resetFieldButton.click();
        waitForField();
        return this;
    }

    @Step("Ожидать появления игрового поля")
    public JoinGamePage waitForField() {
        battlefieldWrapper.shouldBe(visible);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return this;
    }

    @Step("Дождаться активации кнопки присоединения")
    public JoinGamePage waitForJoinButtonEnabled() {
        joinGameButton.shouldBe(enabled);
        return this;
    }

    @Step("Проверить, что кнопка присоединения активна")
    public JoinGamePage verifyJoinButtonEnabled() {
        joinGameButton.shouldBe(enabled);
        return this;
    }

    @Step("Нажать кнопку 'На абордаж!' для присоединения к игре")
    public GamePage clickJoinAndStartGame() {
        joinGameButton.shouldBe(enabled).click();
        return new GamePage();
    }

    @Step("Вернуться в лобби")
    public LobbyPage goBackToLobby() {
        toLobbyButton.click();
        return new LobbyPage();
    }

    @Step("Проверить заголовок страницы присоединения")
    public JoinGamePage verifyTitleContains(String expectedName) {
        title.shouldHave(text(expectedName));
        return this;
    }
}