package pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class GamePage {

    private final SelenideElement turnSpan = $("#turnSpan");
    private final SelenideElement timerDisplay = $("#countdown");
    private final SelenideElement chatLog = $("#chatLog");
    private final SelenideElement leaveButton = $("#leave");
    private final SelenideElement titleSpan = $("#titleSpan");
    private final SelenideElement titleSpanAdditional = $("#titleSpanAdditional");
    private final SelenideElement myField = $("#myField");
    private final SelenideElement enemyField = $("#enemyField");
    private final SelenideElement gameWrapper = $("#gameWrapper");
    private final SelenideElement myTitleSpan = $("#myTitleSpan");
    private final SelenideElement enemyTitleSpan = $("#enemyTitleSpan");

    // Локатор для сообщений о победе/поражении
    private final SelenideElement victoryOrdefeatMessage = $("#turnSpan");

    @Step("Ожидать начала игры")
    public GamePage waitForGameStart() {
        titleSpan.shouldHave(Condition.not(text("Ожидание игрока")));
        turnSpan.shouldBe(visible);
        return this;
    }

    @Step("Проверить, что игра началась")
    public GamePage verifyGameStarted() {
        titleSpan.shouldHave(Condition.not(text("Ожидание игрока")));
        turnSpan.shouldBe(visible);
        timerDisplay.shouldBe(visible);
        return this;
    }

    @Step("Получить имя текущего игрока")
    public String getCurrentTurnPlayer() {
        String turnText = turnSpan.shouldBe(visible).getText();
        if (turnText.contains("Ход:")) {
            return turnText.replace("Ход:", "").trim();
        }
        return turnText;
    }

    @Step("Проверить, что ход принадлежит игроку {expectedPlayer}")
    public GamePage verifyTurnIs(String expectedPlayer) {
        turnSpan.shouldHave(text(expectedPlayer));
        return this;
    }

    @Step("Выполнить выстрел по координатам x={x}, y={y}")
    public GamePage shoot(int x, int y) {
        SelenideElement cell = enemyField.$(By.id("en|b_" + x + "_" + y));
        cell.shouldBe(visible).click();
        sleep(500);
        return this;
    }

    @Step("Выполнить выстрел по клетке с координатами {coordinate} (например А1)")
    public GamePage shoot(String coordinate) {
        // Преобразование координат типа "А1" в x, y
        int x = coordinate.toUpperCase().charAt(0) - 'А';
        int y = Integer.parseInt(coordinate.substring(1)) - 1;
        return shoot(x, y);
    }

    @Step("Проверить выстрел в чате")
    public GamePage verifyShot(String playerName, String cell) {
        chatLog.shouldHave(text(playerName + "> " + cell));
        return this;
    }

    @Step("Проверить результат выстрела в чате")
    public GamePage verifyShotResult(String expectedMessage) {
        if (expectedMessage.isEmpty()) {
            chatLog.shouldHave(or("Chatlog", text("Мимо"), text("Убил"), text("Ранил")));
        } else {
            chatLog.shouldHave(text(expectedMessage));
        }
        return this;
    }

    @Step("Проверить попадание")
    public GamePage verifyHit() {
        chatLog.shouldHave(text("Ранил"));
        return this;
    }

    @Step("Проверить промах")
    public GamePage verifyMiss() {
        chatLog.shouldHave(text("Мимо!"));
        return this;
    }

    @Step("Проверить уничтожение корабля")
    public GamePage verifyKill() {
        chatLog.shouldHave(text("Убил"));
        return this;
    }

    @Step("Проверить сообщение о победе для победителя")
    public GamePage verifyVictoryMessageForWinner() {
        victoryOrdefeatMessage.shouldBe(visible);
        String victoryText = victoryOrdefeatMessage.getText();

        boolean hasVictoryMessage = victoryText.contains("Поздравляем с победой");
        assertThat(hasVictoryMessage)
                .as("Сообщение о победе не найдено. Текст: %s", victoryText)
                .isTrue();

        return this;
    }

    @Step("Проверить сообщение о поражении для проигравшего")
    public GamePage verifyDefeatMessageForLoser(String winnerName, String loserName) {
        victoryOrdefeatMessage.shouldBe(visible);
        String defeatText = victoryOrdefeatMessage.getText();

        // Варианты сообщений о поражении
        boolean hasDefeatMessage = defeatText.contains("Поздравляем") ||
                defeatText.contains("победил");

        assertThat(hasDefeatMessage)
                .as("Сообщение о поражении не найдено. Текст: %s", defeatText)
                .isTrue();

        // Проверяем, что имя победителя упоминается, а имя проигравшего - нет
        victoryOrdefeatMessage.shouldHave(text(winnerName));
        victoryOrdefeatMessage.shouldNotHave(text(loserName));

        return this;
    }

    @Step("Выйти из игры через кнопку")
    public LobbyPage leaveGameGracefully() {
        leaveButton.shouldBe(visible).click();
        return new LobbyPage();
    }

    @Step("Дождаться окончания таймера")
    public GamePage waitForTimerEnd() {
        timerDisplay.shouldHave(text("00:00"));
        return this;
    }

    @Step("Проверить, что таймер запущен")
    public GamePage verifyTimerStarted() {
        timerDisplay.shouldNotHave(text("00:00"));
        return this;
    }

    @Step("Проверить, что отображается имя игрока {playerName} в заголовке")
    public GamePage verifyPlayerNameInTitle(String playerName) {
        titleSpan.shouldHave(text(playerName));
        return this;
    }

    @Step("Проверить, что отображается имя противника {enemyName}")
    public GamePage verifyEnemyName(String enemyName) {
        enemyTitleSpan.shouldHave(text(enemyName));
        return this;
    }

    @Step("Получить текст сообщения о победе")
    public String getVictoryOrDefeatMessageText() {
        return victoryOrdefeatMessage.shouldBe(visible).getText();
    }
}
