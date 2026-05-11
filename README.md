# Battle City

Клон классической аркады Battle City (1990, Namco) на Java.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Maven](https://img.shields.io/badge/build-Maven-blue)

## Требования

| Компонент | Версия |
|-----------|--------|
| Java JDK  | 17 или новее |
| Maven     | не нужен — используется Maven Wrapper (`mvnw.cmd`) |

Скачать Java: https://www.oracle.com/java/technologies/downloads/

Проверить установку:
```
java -version
```

---

## Сборка и запуск

### Windows

```cmd
cd battle-city
mvnw.cmd clean package
java -jar target/battle-city-1.0-SNAPSHOT.jar
```

### Linux / macOS

```bash
cd battle-city
chmod +x mvnw
./mvnw clean package
java -jar target/battle-city-1.0-SNAPSHOT.jar
```

> При первом запуске `mvnw` автоматически скачает Maven (~10 МБ). Интернет нужен только один раз.

---

## Управление

| Клавиша | Действие |
|---------|----------|
| W / ↑ | Вперёд |
| S / ↓ | Назад |
| A / ← | Влево |
| D / → | Вправо |
| SPACE | Выстрел |
| ESC / P | Пауза |
| ENTER | Подтвердить в меню |

---

## Геймплей

- Уничтожь всех 10 врагов на уровне — переход на следующий
- Не дай врагам уничтожить орла (база внизу карты)
- 3 жизни, 3 уровня, после третьего — цикл с ростом сложности

### Типы врагов

| Тип | Цвет | Здоровье | Особенность |
|-----|------|----------|-------------|
| BASIC | Серый | 1 | Медленный |
| FAST | Бирюза | 1 | Быстрый |
| ARMORED | Красный | 4 | Прочный |

---

## Структура проекта

```
battle-city/
├── src/main/java/com/battlecity/
│   ├── Main.java              — точка входа
│   ├── Game.java              — главный класс игры
│   ├── GameLoop.java          — игровой цикл 60 FPS
│   ├── Constants.java         — константы
│   ├── core/                  — состояния и ввод
│   ├── entity/                — танки, пули, взрывы
│   ├── map/                   — карты и тайлы
│   ├── skin/                  — система скинов
│   ├── ai/                    — ИИ врагов
│   ├── ui/                    — меню, HUD
│   └── util/                  — генератор спрайтов
│
└── src/main/resources/
    ├── maps/
    │   ├── level1.txt
    │   ├── level2.txt
    │   └── level3.txt
    └── assets/
        ├── tiles/             — текстуры мира (PNG 16×16)
        └── skins/
            ├── classic/       — спрайты танков (PNG 16×16)
            ├── steel/
            └── neon/
```

---

## Добавление своих текстур

Игра работает без PNG-файлов — все спрайты генерируются программно как заглушки.

### Текстуры мира
Положи в `src/main/resources/assets/tiles/`:

```
tile_brick.png     tile_steel.png    tile_water.png
tile_water2.png    tile_bush.png     tile_ice.png
tile_empty.png     base_alive.png    base_dead.png
```

### Спрайты танков (на каждый скин отдельно)
Положи в `src/main/resources/assets/skins/classic/`:

```
player_up.png      player_down.png   player_left.png   player_right.png
enemy_basic_up.png ...               (+ down, left, right для каждого типа)
enemy_fast_up.png  ...
enemy_armored_up.png ...
explosion_1.png    explosion_2.png   explosion_3.png   explosion_4.png
bullet.png         ui_life.png       ui_enemy.png
```

Все спрайты: **16×16 пикселей**, формат **PNG**.

После добавления файлов — пересобери проект:
```
mvnw.cmd clean package
```

---

## Лицензия

MIT
