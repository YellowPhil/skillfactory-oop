#!/bin/bash

# Проверить наличие скомпилированных классов
if [ ! -d "bin" ]; then
    echo "Ошибка: Проект не скомпилирован. Запустите ./compile.sh"
    exit 1
fi

# Запуск приложения
echo "Запуск приложения..."
java -cp bin FinanceApp

