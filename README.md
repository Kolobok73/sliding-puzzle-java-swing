# Sliding Puzzle (Java Swing)

Классическая игра-пазл на Java Swing: окно с разрезанной картинкой, кусочки можно перетаскивать мышью и собирать в правильный порядок. На старте предлагается выбрать одну из двух картинок.

## Стек

- **Java** (Swing/AWT)
- `JFrame`, `JPanel`, `JOptionPane`
- `MouseListener`, `MouseMotionListener` — для drag-and-drop

## Структура

```
src/
  Main.java                      — точка входа, диалог выбора картинки
  PuzzleFrame.java               — главное окно, сборка пазла, проверка победы
  PuzzleMouseListener.java       — обработка клика и захвата куска
  PuzzleMouseMotionListener.java — обработка перетаскивания мышью
resources/
  Image1/  (piece0…piece15.jpg)  — первая картинка, 16 кусков
  Image2/  (piece16…piece31.jpg) — вторая картинка, 16 кусков
```

## Запуск

Через IntelliJ IDEA: открыть папку как проект, запустить `Main`.

Через CLI:

```bash
cd src
javac Main.java PuzzleFrame.java PuzzleMouseListener.java PuzzleMouseMotionListener.java
cd ..
java -cp src Main
```

(Картинки подгружаются по относительному пути `resources/Image1` или `resources/Image2`.)
