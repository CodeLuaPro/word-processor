package edu.curtin;

import javafx.scene.input.KeyCombination;

public interface IShortcutHandler
{
    public KeyCombination getKeyCombination();
    public void makeChanges();
}
