@echo off

REM Создать директорию для скомпилированных классов
if not exist bin mkdir bin

REM Компиляция всех Java файлов
echo Компиляция проекта...
javac -d bin -sourcepath src src/FinanceApp.java

if %ERRORLEVEL% EQU 0 (
    echo Компиляция успешно завершена!
) else (
    echo Ошибка компиляции
    exit /b 1
)

