package edu.curtin;

public class PluginMain implements IPlugin, IButtonHandler
{
    private IAppService appService;
    @Override
    public void buttonClicked()
    {
        String searchTerm = appService.getInput("Text Search Plugin", "Enter search term:");
        if (searchTerm.isEmpty()) {
            return;
        }
        String fullText = appService.getFullText();
        int caretPos = appService.getCaretPosition();
        int startIndex = fullText.indexOf(searchTerm);
        if (startIndex >= caretPos) {
            int endIndex = startIndex + searchTerm.length();
            appService.setSelectionRange(startIndex, endIndex);
        }
    }

    @Override
    public void start(IAppService appService)
    {
        this.appService = appService;
        appService.createButton("Find", this);
    }

    @Override
    public void getString(String text)
    {

    }

}
