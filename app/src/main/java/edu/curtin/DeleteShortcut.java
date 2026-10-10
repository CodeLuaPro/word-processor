package edu.curtin;

import java.util.ResourceBundle;

public class DeleteShortcut extends Shortcut implements IShortcutHandler
{

    public DeleteShortcut(IAppService appService, ResourceBundle bundle)
    {
        super(appService, bundle);
    }

    @Override
    public void makeChanges()
    {
        String fullText = appService.getFullText();
        int position = getRequiredPosition();
        int textLength = text.length();
        String targetSubstring = fullText.substring(position, position + textLength);
        if (targetSubstring.equals(text)) {
            // substring deletion found here
            // https://softwareengineering.stackexchange.com/questions/378417/java-string-substring-and-stringbuilder-delete-methods
            StringBuilder sb = new StringBuilder(fullText);
            sb.delete(position, position + textLength);
            appService.overwriteMainText(sb.toString());
            appService.setCaretPosition(position);
        }
    }
}
