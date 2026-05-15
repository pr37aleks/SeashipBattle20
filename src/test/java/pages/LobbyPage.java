package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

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

    // Селектор для ячеек поля
    private static final String CELL_SELECTOR = "bla|b_%d_%d";
    private static final String GAME_URL_PATH = "/games/";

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
        webdriver().shouldHave(urlContaining(GAME_URL_PATH));
        String currentUrl = webdriver().driver().url();
        return extractGameIdFromUrl(currentUrl);
    }

    private String extractGameIdFromUrl(String currentUrl) {
        String path = URI.create(currentUrl).getPath();
        String normalizedPath = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        return normalizedPath.substring(normalizedPath.lastIndexOf("/") + 1);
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

    // Установка корабля по списку координат (x - строка, y - столбец, начиная с 0)
    public void placeShip(int[][] coordinates, ChromeDriver driver) {
        int length = coordinates.length; // количество палуб

        // Если корабль однопалубный — достаточно клика по ячейке
        if (length == 1) {
            SelenideElement cell = getCell(coordinates[0][0], coordinates[0][1]);
            cell.click();
            return;
        }

        // Для многопалубных — симуляция растягивания
        SelenideElement startCell = getCell(coordinates[0][0], coordinates[0][1]);
        SelenideElement endCell = getCell(coordinates[length - 1][0], coordinates[length - 1][1]);

        Actions actions = new Actions(driver);
        actions.clickAndHold(startCell)          // зажать на первой ячейке
                .moveToElement(endCell)           // переместить на последнюю
                .release()                        // отпустить
                .perform();
    }

    // Вспомогательный метод для получения ячейки по координатам
    private SelenideElement getCell(int x, int y) {
        String selector = String.format(CELL_SELECTOR, x, y);
        return $(By.id(selector)).shouldBe(visible);
    }

    // Получает расстановку вертикально и горизонтально расположенных кораблей
    public int[][][] findShipsCoordinates(int[][] matrix) {
        int n = matrix.length;
        boolean[][] visited = new boolean[n][n];
        List<int[][]> ships = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (matrix[i][j] != 0 && !visited[i][j]) {
                    int shipSize = matrix[i][j];

                    // Определяем ориентацию корабля (горизонтальный или вертикальный)
                    boolean isHorizontal = false;
                    if (j + 1 < n && matrix[i][j + 1] == shipSize) {
                        isHorizontal = true;
                    }

                    // Находим конец корабля
                    int endRow = i;
                    int endCol = j;

                    if (isHorizontal) {
                        while (endCol + 1 < n && matrix[i][endCol + 1] == shipSize) {
                            endCol++;
                        }
                    } else {
                        while (endRow + 1 < n && matrix[endRow + 1][j] == shipSize) {
                            endRow++;
                        }
                    }

                    // Отмечаем все клетки корабля как посещенные
                    for (int row = i; row <= endRow; row++) {
                        for (int col = j; col <= endCol; col++) {
                            visited[row][col] = true;
                        }
                    }

                    // Добавляем координаты корабля
                    if (shipSize == 1) {
                        ships.add(new int[][]{{i, j}});
                    } else {
                        ships.add(new int[][]{{i, j}, {endRow, endCol}});
                    }
                }
            }
        }

        return ships.toArray(new int[0][][]);
    }
}
