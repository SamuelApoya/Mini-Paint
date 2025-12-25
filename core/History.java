package core;

import java.util.ArrayDeque;
import java.util.Deque;

public class History {
    private final Deque<CanvasMemento> undo = new ArrayDeque<>();
    private final Deque<CanvasMemento> redo = new ArrayDeque<>();
    private final int capacity;

    public History(int capacity) {
        this.capacity = Math.max(1, capacity);
    }

    public void snapshotForUndo(CanvasMemento canvasMemento) {
        if (canvasMemento == null) return;
        undo.push(canvasMemento);
        trim(undo);
        redo.clear();
    }

    public void pushUndo(CanvasMemento canvasMemento) {
        if (canvasMemento == null) return;
        undo.push(canvasMemento);
        trim(undo);
    }

    public void pushRedo(CanvasMemento canvasMemento) {
        if (canvasMemento == null) return;
        redo.push(canvasMemento);
        trim(redo);
    }

    public CanvasMemento popUndo() { return undo.isEmpty() ? null : undo.pop(); }
    public CanvasMemento popRedo() { return redo.isEmpty() ? null : redo.pop(); }

    public boolean canUndo() { return !undo.isEmpty(); }
    public boolean canRedo() { return !redo.isEmpty(); }

    public void clear() { undo.clear(); redo.clear(); }

    private void trim(Deque<CanvasMemento> stack) {
        while (stack.size() > capacity) stack.removeLast();
    }
}
