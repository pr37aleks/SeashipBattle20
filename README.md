# Авто-тесты для игры Морской Бой 2.0

## Системные требования
Для запуска тестов и получения отчета необходимо установить Maven и Allure.

## Запуск всех тестов
`mvn clean test`

### Запуск отдельно TC-12
`mvn clean test -Dtest=SeaBattleTests#testPlayerLeave_OpponentWins`

### Запуск отдельно TC-16
`mvn clean test -Dtest=SeaBattleTests#testFullGameFlowFromLoginToFirstShot`

## Allure report
### Генерация отчёта из результатов
`allure generate allure-results --clean`

### Открыть отчёт
`allure open allure-report`