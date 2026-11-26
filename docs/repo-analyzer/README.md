# Анализатор репозитория

[Монолит](https://github.com/meynenaeidethea/kfd-engineering-loop/commit/9e692a4188f2f581971cddb1c30f04c8cfa7eed4) · [Модули](https://github.com/meynenaeidethea/kfd-engineering-loop/commit/ed1de5d8d40ee0ad658a236d5671b0c95309c297) · [Зелёный CI](https://github.com/meynenaeidethea/kfd-engineering-loop/actions/runs/45908818158)

## Запуск

Укажи путь к каталогу и запусти команду из корня проекта.

```bash
bash ./gradlew -q :cli:run --args='"/путь/к/каталогу"'
```

Так выглядит вывод для `src/A.kt`, `src/B.kt`, пустого `README.md` и `notes.txt`.

```text
kt: 2 files, 4 lines
md: 1 files, 0 lines
src/A.kt: 2 lines
src/B.kt: 2 lines
README.md: 0 lines
```

## Эксперимент со сборкой

Перед заменой `sumOf` на `fold` ожидал, что ядро перекомпилируется, а `:cli:compileKotlin` останется `UP-TO-DATE`, так как публичные сигнатуры сохраняются.

Запустил `bash ./gradlew build --console=plain` до и после правки, без `clean`.

```text
До правки
> Task :core:compileKotlin UP-TO-DATE
> Task :cli:compileKotlin UP-TO-DATE

После правки
> Task :core:compileKotlin
> Task :cli:compileKotlin UP-TO-DATE
```

Прогноз совпал. Gradle повторно использовал скомпилированный CLI, а его тесты прошли с обновлённым ядром.
