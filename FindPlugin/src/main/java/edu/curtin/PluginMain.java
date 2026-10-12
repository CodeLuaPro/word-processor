package edu.curtin;

import java.text.Normalizer;
import java.util.ResourceBundle;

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
        if (keyCode == 114) { //F3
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

    private void setSelection()
    {
        String searchTerm = appService.getInput("Text Search Plugin", "Enter search term:");
        if (searchTerm == null || searchTerm.isEmpty())
        {
            return;
        }
        String fullText = appService.getFullText();
        //  I chose nfkd because it decomposes words like café into cafe and the accent
        // This allows searching with purely English letters.
        String fullNormalizedText = Normalizer.normalize(fullText, Normalizer.Form.NFKD).toLowerCase();
        String normalizedSearchTerm = Normalizer.normalize(searchTerm, Normalizer.Form.NFKD).toLowerCase();
        int caretPos = appService.getCaretPosition();
        int startIndex = fullNormalizedText.indexOf(normalizedSearchTerm, caretPos);
        if (startIndex >= caretPos)
        {
            int endIndex = startIndex + searchTerm.length();
            appService.setSelectionRange(startIndex, endIndex);
        }
    }
}
