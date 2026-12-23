<h1 align="center">AutoSwap</h1>

<p align="center">
  Меняй экипировку одной клавишей или выбирай предмет для левой руки из радиального меню.<br>
  <strong>Fabric</strong> · Клиентский мод · English / Русский
</p>

<p align="center">
  <a href="https://modrinth.com/mod/autoswap-qol/versions"><strong>Скачать с Modrinth</strong></a> ·
  <a href="https://github.com/Somik077/autoswap-source/actions/workflows/build.yml">Сборки</a> ·
  <a href="https://github.com/Somik077/autoswap-source/issues/new?template=bug.yml">Сообщить об ошибке</a> ·
  <a href="README.md">English</a>
</p>

<p align="center"><img src="docs/media/04-multi-swap.gif" width="820" alt="Одно нажатие меняет меч, лук и тотем на булаву, арбалет и щит"></p>

## Одна клавиша, три свапа

В примере выше клавиша **K** переключает три слота. Повторное нажатие возвращает прежний комплект. Создай свап и нажми **«Добавить пару»**, чтобы назначить несколько действий на одну клавишу. У каждой пары свой целевой слот.

| Пример бинда | Предметы | Слот |
| :---: | --- | --- |
| <kbd>G</kbd> | Тотем ↔ Щит | Левая рука |
| <kbd>R</kbd> | Элитры ↔ Нагрудник | Грудь |
| <kbd>V</kbd> | Меч ↔ Булава | Хотбар 1 |

## С чего начать

1. Установи [Fabric Loader](https://fabricmc.net/use/installer/) и [Fabric API](https://modrinth.com/mod/fabric-api) для своей версии Minecraft.
2. Выбери сборку из таблицы ниже и положи JAR в папку `mods` клиента.
3. В мире нажми <kbd>Правый Shift</kbd>. Выбери два предмета, слот и клавишу. Бинды выше приведены для примера.

Перед игрой на сервере проверь его правила.

| Minecraft | JDK | Исходники | Скачать |
| --- | :---: | --- | --- |
| 1.21 | 21 | [versions/1.21](versions/1.21/) | [AutoSwap 1.21](https://modrinth.com/mod/autoswap-qol/version/eOEPLble) |
| 1.21.4 | 21 | [Корень репозитория](./) | [AutoSwap 1.21.4](https://modrinth.com/mod/autoswap-qol/version/ceXXGnq7) |
| 1.21.8 | 21 | [versions/1.21.8](versions/1.21.8/) | [AutoSwap 1.21.8](https://modrinth.com/mod/autoswap-qol/version/gRVUEeBL) |
| 1.21.11 | 21 | [versions/1.21.11](versions/1.21.11/) | [AutoSwap 1.21.11](https://modrinth.com/mod/autoswap-qol/version/Kwr58coc) |
| 26.1 | 25 | [versions/26.1](versions/26.1/) | [AutoSwap 26.1](https://modrinth.com/mod/autoswap-qol/version/qWidQIx6) |

## Радиальное меню

Добавь в колесо **от 3 до 6 предметов**. Зажми клавишу радиального меню, наведи курсор на предмет и отпусти, чтобы взять его в левую руку. Для отмены верни курсор в центр.

<p align="center"><img src="docs/media/03-radial-menu.gif" width="700" alt="Выбор предмета в радиальном меню"></p>

## Настройка комплектов

Храни отдельные профили для боя, полётов и добычи ресурсов. Ищи свапы по названию, ID предмета или бинду. К клавишам и кнопкам мыши можно добавить Shift, Ctrl или Alt.

<p align="center"><img src="docs/media/01-main-menu.gif" width="700" alt="Профили и поиск предметов в главном меню"></p>

<details>
<summary><strong>Фильтры предметов</strong></summary>

Выбирай меч с «Остротой V» и остатком прочности от 75%. Для особых предметов доступны фильтры по части названия и Custom Model Data.

<p align="center"><img src="docs/media/06-item-filters.gif" width="660" alt="Фильтры предметов"></p>

</details>

<details>
<summary><strong>Быстрый свап</strong></summary>

Предмет из руки сразу попадает в пару. Мод предлагает слот брони, левую руку или хотбар. Можно указать конкретную ячейку или текущий слот.

<p align="center"><img src="docs/media/05-quick-swap.gif" width="660" alt="Быстрый свап"></p>

</details>

<details>
<summary><strong>Уведомления HUD</strong></summary>

Уведомление показывает, какие предметы поменялись и сколько их осталось. Его можно передвинуть или отключить.

<p align="center"><img src="docs/media/02-offhand-swap.gif" width="660" alt="Уведомления HUD"></p>

</details>

<details>
<summary><strong>Цвета и звуки</strong></summary>

Выбери акцентный цвет, настрой градиент, звуковую тему и громкость.

<p align="center"><img src="docs/media/07-customization.gif" width="660" alt="Цвета и звуки"></p>

</details>

## Разработка

В ветке `main` находятся все пять проектов. У каждого свой Gradle Wrapper. Чтобы собрать одну версию, открой каталог с её исходниками, выбери JDK из таблицы и выполни `./gradlew build` (в Windows — `.\gradlew.bat build`).

Чтобы собрать все версии из корня репозитория, установи Python 3.9+ и укажи пути к двум JDK в `JAVA_21_HOME` и `JAVA_25_HOME`.

```sh
python scripts/build.py
```

Для одной версии добавь её номер к команде, например `python scripts/build.py 1.21.8`. Проверенные JAR попадают в `build/releases/`. GitHub Actions запускает проверку сборок при пушах и pull request в `main`. Для проверки в игре запусти `./gradlew runClient` из каталога нужной версии.

[Сообщить об ошибке](https://github.com/Somik077/autoswap-source/issues/new?template=bug.yml) · [Предложить функцию](https://github.com/Somik077/autoswap-source/issues/new?template=feature.yml) · [Галерея Modrinth](https://modrinth.com/mod/autoswap-qol/gallery)
