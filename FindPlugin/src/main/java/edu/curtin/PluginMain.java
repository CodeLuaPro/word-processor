package edu.curtin;

public class PluginMain implements IPlugin, IButtonHandler, IFnKeyHandler
{
    private IAppService appService;

    @Override
    public void buttonClicked()
    {
        setSelection();
    }

    @Override
    public void fnKeyPressed(int keyCode)
    {
        if (keyCode == 114) {
            setSelection();
        }
    }

    @Override
    public void start(IAppService appService)
    {
        this.appService = appService;
        appService.createButton("Find", this);
        appService.registerFnKeyHandler(this);
    }

    @Override
    public void getString(String text)
    {

    }

    private void setSelection()
    {
        String searchTerm = appService.getInput("Text Search Plugin", "Enter search term:");
        if (searchTerm == null || searchTerm.isEmpty())
        {
            return;
        }
        String fullText = appService.getFullText();
        int caretPos = appService.getCaretPosition();
        int startIndex = fullText.indexOf(searchTerm);
        if (startIndex >= caretPos)
        {
            int endIndex = startIndex + searchTerm.length();
            appService.setSelectionRange(startIndex, endIndex);
        }
    }
}
