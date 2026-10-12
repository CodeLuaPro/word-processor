package edu.curtin;

import java.util.Locale;

public interface IAppService
{
    public void createButton(String text, IButtonHandler buttonHandler);
    public void registerButtonHandler(IButtonHandler buttonHandler);
    public void registerTextHandler(ITextHandler textHandler); // not used, but still required by the spec
    public void registerFnKeyHandler(IFnKeyHandler fnKeyHandler);
    public String getFullText();
    public int getCaretPosition();
    public int getStartOfCurLine();
    public int[] getSelectionRange(); // not used, but still required by the spec
    public Locale getLocale();
    public String getInput(String title, String headerText);

    public void setCaretPosition(int position);
    public void setSelectionRange(int start, int end);
    public void overwriteMainText(String text);
}
