package pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class LobbyPage {

    private final SelenideElement gameConfigSelect = $("#gameConf");
    private final SelenideElement randomFillButton = $("#btnFill");
    private final SelenideElement resetFieldButton = $("#btnReset");
    private final SelenideElement createGameButton = $("#btnNewGame");
    private final SelenideElement battlefieldWrapper = $("#battlefieldWrapper");
    private final ElementsCollection gameRows = $$("#gamesTable tbody tr");
    private final SelenideElement gamesTable = $("#gamesTable");
    private final SelenideElement logoutButton = $("form button.standardBtn");

    // Локаторы для кнопок в таблице игр
    private final String joinButtonSelector = ".btnJoin";
    private final String viewButtonSelector = ".btnView";

    @Step("Ожидать появления игрового поля")
    public LobbyPage waitForField() {
        battlefieldWrapper.shouldBe(visible);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return this;
    }

    @Step("Выбрать конфигурацию поля: {configName}")
    public LobbyPage selectGameConfig(String configName) {
        gameConfigSelect.shouldBe(visible).selectOption(configName);
        waitForField();
        return this;
    }

    @Step("Выполнить автоматическую расстановку кораблей")
    public LobbyPage autoPlaceShips() {
        randomFillButton.shouldBe(visible).click();
        waitForCreateButtonEnabled();
        return this;
    }

    @Step("Очистить поле")
    public LobbyPage clearField() {
        resetFieldButton.click();
        waitForField();
        return this;
    }

    @Step("Дождаться активации кнопки создания игры")
    public LobbyPage waitForCreateButtonEnabled() {
        createGameButton.shouldBe(enabled);
        return this;
    }

    @Step("Проверить, что кнопка создания игры активна")
    public LobbyPage verifyCreateButtonEnabled() {
        createGameButton.shouldBe(enabled);
        return this;
    }

    @Step("Создать новую игру")
    public String createGame() {
        createGameButton.shouldBe(enabled).click();
        sleep(2000);
        String currentUrl = webdriver().driver().url();
        return currentUrl.substring(currentUrl.lastIndexOf("/") + 1);
    }

    @Step("Проверить, что кнопка создания игры неактивна")
    public LobbyPage verifyCreateButtonDisabled() {
        createGameButton.shouldBe(disabled);
        return this;
    }

    @Step("Нажать кнопку присоединения к игре {gameId}")
    public JoinGamePage joinGame(String gameId) {
        SelenideElement joinButton = $(By.id(gameId)).$(joinButtonSelector);
        joinButton.shouldBe(visible).click();
        return new JoinGamePage();
    }

    @Step("Проверить, что игра {gameId} отображается в списке с игроком {expectedPlayer}")
    public LobbyPage verifyGameInList(String gameId, String expectedPlayer) {
        SelenideElement gameRow = $(By.id(gameId));
        gameRow.shouldBe(visible);
        gameRow.shouldHave(text(expectedPlayer));
        return this;
    }

    @Step("Проверить, что игра {gameId} отображается в списке (любой игрок)")
    public LobbyPage verifyGameExistsInList(String gameId) {
        SelenideElement gameRow = $(By.id(gameId));
//        try {
//            Thread.sleep(2000);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
        gameRow.should(exist);
        gameRow.shouldBe(visible);
        return this;
    }

    @Step("Проверить, что игра {gameId} отсутствует в списке")
    public LobbyPage verifyGameNotInList(String gameId) {
        SelenideElement gameRow = $(By.id(gameId));
        gameRow.shouldBe(disappear);
        return this;
    }

    @Step("Проверить, что игра {gameId} имеет статус WAITING (отображается кнопка присоединения)")
    public LobbyPage verifyGameHasJoinButton(String gameId) {
        SelenideElement joinButton = $(By.id(gameId)).$(joinButtonSelector);
        joinButton.shouldBe(visible);
        return this;
    }

    @Step("Получить список всех ожидающих игр")
    public ElementsCollection getWaitingGames() {
        return $$("#gamesTable tbody tr:has(.btnJoin)");
    }

    @Step("Выйти из лобби")
    public LoginPage logout() {
        logoutButton.click();
        return new LoginPage();
    }
}