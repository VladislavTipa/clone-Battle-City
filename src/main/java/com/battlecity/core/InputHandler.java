package com.battlecity.core;

import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class InputHandler implements KeyEventDispatcher {
    private final Set<Integer> pressedKeys  = new HashSet<>();
    private final Set<Integer> justPressedKeys = new HashSet<>();
    private final Set<Integer> pendingKeys  = new HashSet<>();

    public InputHandler() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        if (e.getID() == KeyEvent.KEY_PRESSED) {
            if (!pressedKeys.contains(code)) {
                synchronized (pendingKeys) { pendingKeys.add(code); }
            }
            pressedKeys.add(code);
        } else if (e.getID() == KeyEvent.KEY_RELEASED) {
            pressedKeys.remove(code);
        }
        return false; // не поглощаем событие
    }

    public void update() {
        justPressedKeys.clear();
        synchronized (pendingKeys) {
            justPressedKeys.addAll(pendingKeys);
            pendingKeys.clear();
        }
    }

    public boolean isPressed(int keyCode) {
        return pressedKeys.contains(keyCode);
    }

    public boolean isJustPressed(int keyCode) {
        return justPressedKeys.contains(keyCode);
    }
}
