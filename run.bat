@echo off

REM Проверить наличие скомпилированных классов
if not exist bin (
    echo Ошибка: Проект не скомпилирован. Запустите compile.bat
    exit /b 1
)

REM Запуск приложения
echo Запуск приложения...
java -cp bin FinanceApp

