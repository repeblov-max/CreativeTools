# Creative Tools

Fabric-мод для **Minecraft 1.21.1**. Работает только в креативе.

Небольшая кнопка `CT` в правом верхнем углу экрана креативного инвентаря открывает панель с тремя тумблерами. **Тумблер только разрешает функцию — само действие выполняется отдельно.**

## Возможности

| Тумблер | Что делает |
|---|---|
| **Копирование** | Зажав `Ctrl`, возьми любой предмет в инвентаре и перетащи его в свободный слот — появится точная копия. Простой `Ctrl+клик` кладёт копию в первый свободный слот. Работают блоки, броня, зачарованные предметы и любые другие — данные (Data Components) сохраняются полностью. |
| **Умная сортировка** | Группирует одинаковые предметы, стакает их до лимита и раскладывает по категориям: блоки, броня, инструменты, редстоун, еда, прочее. Запуск: кнопка **Sort [K]** в панели или клавиша `K`. |
| **Удаление предметов** | Очищает все 36 слотов инвентаря (9 слотов hotbar и 27 основных). Броню и слот второй руки не трогает. Требует подтверждения: нажми `X` дважды в течение 5 секунд или дважды нажми кнопку в панели. |

Если тумблер выключен, всё работает как в ванильном Minecraft.

## Управление

- Панель — кнопка `CT` в правом верхнем углу креативного инвентаря.
- `K` — сортировка (если включён соответствующий тумблер).
- `X` — очистка инвентаря, два нажатия для подтверждения.
- `Esc` — закрыть панель.

Настройки сохраняются в `config/creativetools.json`.

## Установка

1. Установи [Fabric Loader](https://fabricmc.net/use/) для Minecraft 1.21.1.
2. Установи [Fabric API](https://modrinth.com/mod/fabric-api).
3. Положи `creativetools-1.0.0.jar` в папку `mods`.

## Сборка из исходников

Нужен JDK 21.

```bash
./gradlew build
```

Готовый JAR: `build/libs/creativetools-1.0.0.jar`.
Для запуска тестового клиента: `./gradlew runClient`.

## English

A small `CT` button in the top-right corner of the creative inventory opens a panel with three toggles. A toggle only **enables** a feature — the action is performed separately.

- **Copy** — hold `Ctrl`, pick any item in your inventory and drag it into a free slot to duplicate it. `Ctrl+click` copies into the first free slot. All item data (components, enchantments, damage, custom names) is preserved.
- **Smart sort** — stacks equal items together and sorts them by category. Press `K` or the panel button.
- **Clear** — clears the 36 inventory slots, with a confirmation step (`X` twice).

When everything is disabled the mod behaves exactly like vanilla.

## Публикация (GitHub / Modrinth / CurseForge)

```bash
git init
git remote add origin https://github.com/<твой-логин>/CreativeTools.git
git add .
git commit -m "Initial commit"
git tag v1.0.0
git push --follow-tags
```

GitHub Actions (`build.yml`) соберёт мод и приложит JAR к Release с тегом `v1.0.0`.
Этот же `build/libs/creativetools-1.0.0.jar` загружается на Modrinth и CurseForge:

- Minecraft `1.21.1`, загрузчик `Fabric`, Java 21.
- Обязательная зависимость: `fabric-api` (версия `0.116.11+1.21.1` и выше).
- Категории: Utility / QoL (на Modrinth), Miscellaneous (на CurseForge).
- Описание и скриншоты — из этого README.

## License

MIT — see [LICENSE](LICENSE).
