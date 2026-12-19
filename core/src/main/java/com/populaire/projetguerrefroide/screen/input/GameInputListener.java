package com.populaire.projetguerrefroide.screen.input;

public interface GameInputListener {
    void onClick(int x, int y);
    void onRightClick(int x, int y);
    void onHover(int x, int y);
    void onEscape();
}
