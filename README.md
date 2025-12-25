# Mini Paint

Mini Paint is a Java Swing desktop drawing application that provides a simple canvas for creating sketches, shapes, and text. It includes common paint tools, color selection, size control, and basic file and editing actions such as save, print, undo, and redo.

---

## Features

### Drawing Tools
* Selection
* Pencil
* Brush
* Eraser
* Line
* Rectangle
* Circle
* Text
* Fill (paint bucket)

### Editing & Controls
* Adjustable size slider (applies to strokes, shapes, and text)
* Color strip with quick swatches and a More… color picker
* Undo / Redo (toolbar buttons + keyboard shortcuts)

### File Actions
* Save canvas as PNG
* Print canvas (scaled to fit page)

### UI Enhancements
* Live previews for shapes while dragging
* Movable text before committing
* Compact toolbar with icons for quick recognition

---

## How to Run

### Requirements
* Java 17 or newer

### Run from Command Line


```bash
javac -d out src/**/*.java
```

```bash
java -cp out MiniPaintApp
```



### Run from an IDE
* Open the project in IntelliJ IDEA or VS Code
* Run `MiniPaintApp`

---

## How to Use

1. Select a Tool  
   Choose a tool from the toolbar at the top of the window.

2. Choose Color and Size  
   * Click a color swatch or use More… to open the system color picker.
   * Adjust the size slider to change stroke, shape, or text size.

3. Draw on the Canvas  
   * Click and drag to draw.
   * Shape tools display a live preview while dragging.
   * The Text tool allows typing and repositioning before pressing Enter to commit.

4. Edit  
   * Ctrl / Cmd + Z → Undo  
   * Ctrl / Cmd + Y or Ctrl / Cmd + Shift + Z → Redo  

5. Save or Print  
   * Click Save to export the drawing as a PNG.
   * Click Print to open the system print dialog.

---

## Screenshots
* Toolbar and drawing tools
* Color picker and size controls
* Canvas with shapes, text, and fill tool

(See the report document for screenshots.)

---

## Notes
* The application runs entirely locally.
* No external libraries are required.
* All drawing tools respond to the current color and size settings where applicable.

---

Author: Samuel Apoya
