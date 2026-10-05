package edu.curtin;

public interface IAppService
{
    public void createButton(String text, IButtonHandler buttonHandler);
    public void registerButtonHandler(IButtonHandler buttonHandler);
    public void registerTextHandler(ITextHandler textHandler);
    public void registerFnKeyHandler(IFnKeyHandler fnKeyHandler);
    public String getFullText();
    public int getCaretPosition();
    public int[] getSelectionRange();
}
