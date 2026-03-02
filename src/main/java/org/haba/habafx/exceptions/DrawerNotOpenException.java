package org.haba.habafx.exceptions;

public class DrawerNotOpenException extends BusinessException {
    public DrawerNotOpenException() {
        super("Cash drawer is not open");
    }

    public DrawerNotOpenException(String message) {
        super(message);
    }
}


