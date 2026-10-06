package edu.curtin;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public class PluginMain implements IPlugin, IButtonHandler
{
    private IAppService appService;
    public PluginMain() {

    }

    @Override
    public void start(IAppService appService)
    {
        this.appService = appService;
        appService.createButton("Insert Date", this);
        appService.registerButtonHandler(this);
    }

    @Override
    public void getString(String text)
    {

    }

    @Override
    public void buttonClicked()
    {
        Locale locale = appService.getLocale();
        ZonedDateTime dateTime = ZonedDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale);
        String formattedDateTime = dateTime.format(formatter);
        String fullText = appService.getFullText();

        int caretPos = appService.getCaretPosition();

        // inserting substring found here:
        // https://www.geeksforgeeks.org/java/stringbuilder-class-in-java-with-examples/
        StringBuilder sb = new StringBuilder(fullText);
        sb.insert(caretPos, formattedDateTime);
        String result = sb.toString();
        // end
        appService.overwriteMainText(result);
    }
}
