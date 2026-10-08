package edu.curtin;

import java.util.Locale;

public interface IAppService
{
    public void createButton(String text, IButtonHandler buttonHandler);
    public void registerButtonHandler(IButtonHandler buttonHandler);
    public void registerTextHandler(ITextHandler textHandler);
    public void registerFnKeyHandler(IFnKeyHandler fnKeyHandler);
    public String getFullText();
    public int getCaretPosition();
    public int getStartOfCurLine();

    public void setCaretPosition(int position);
    public int[] getSelectionRange();
    public void setSelectionRange(int start, int end);
    public Locale getLocale();
    public void overwriteMainText(String text);
    public String getInput(String title, String headerText);
}
