package edu.curtin;

public class InsertShortcut extends Shortcut implements IShortcutHandler
{

    public InsertShortcut(IAppService appService)
    {
        super(appService);
    }

    @Override
    public void makeChanges()
    {
        int position = getRequiredPosition();
        String fullText = appService.getFullText();
        // inserting substring found here:
        // https://www.geeksforgeeks.org/java/stringbuilder-class-in-java-with-examples/
        StringBuilder sb = new StringBuilder(fullText);
        sb.insert(position, text);
        String result = sb.toString();
        // end
        appService.overwriteMainText(result);
        appService.setCaretPosition(position);
    }
}
