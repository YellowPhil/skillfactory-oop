#!/bin/bash

# Создать директорию для скомпилированных классов
mkdir -p bin

# Компиляция всех Java файлов
echo "Компиляция проекта..."
javac -d bin -sourcepath src src/FinanceApp.java

if [ $? -eq 0 ]; then
    echo "✓ Компиляция успешно завершена!"
else
    echo "✗ Ошибка компиляции"
    exit 1
fi

