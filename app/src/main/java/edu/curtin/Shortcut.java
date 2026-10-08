package edu.curtin;

import javafx.scene.input.KeyCombination;

import java.util.ArrayList;
import java.util.List;

public class Shortcut
{
    private KeyCombination keyCombination;
    private int position;
    private String text;
    private String operation;

    public KeyCombination getKeyCombination()
    {
        return keyCombination;
    }

    public void setKeyCombination(KeyCombination keyCombination)
    {
        this.keyCombination = keyCombination;
    }

    public String getOperation()
    {
        return operation;
    }

    public void setOperation(String operation)
    {
        this.operation = operation;
    }

    public String getText()
    {
        return text;
    }

    public void setText(String text)
    {
        this.text = text;
    }

    public int getPosition()
    {
        return position;
    }

    public void setPosition(int position)
    {
        this.position = position;
    }
}
