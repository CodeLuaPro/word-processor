package edu.curtin;

import javafx.scene.input.KeyCombination;

public class Shortcut
{
    protected KeyCombination keyCombination;
    protected String positionText;
    protected String text;
    protected String operation;
    protected IAppService appService;


    public Shortcut(IAppService appService) {
        this.appService = appService;
    }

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

    public String getPositionText()
    {
        return positionText;
    }

    public void setPositionText(String positionText)
    {
        this.positionText = positionText;
    }
}
