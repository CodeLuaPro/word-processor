package edu.curtin;

import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;


/**
 * Example code for setting up a JavaFX GUI.
 */
public class Main extends Application
{
    private static final String DEFAULT_LOCALE = "en-AU";
    private MainUI mainUI;

    public static void main(String[] args)
    {
        Application.launch(args);
    }


    @Override
    public void start(Stage stage)
    {
        // set locale to the user's default locale
        Locale locale = Locale.getDefault();
        var localeString = getParameters().getNamed().get("locale");
        //default translations are in Australian English
        ResourceBundle bundle = ResourceBundle.getBundle("bundle", Locale.forLanguageTag(DEFAULT_LOCALE));
        if (localeString != null)
        {
            try
            {
                locale = Locale.forLanguageTag(localeString);
                // if the user uses the Russian locale, set the translation (this is the only supported translation)
                if (localeString.equalsIgnoreCase("ru-ru")) {
                    bundle = ResourceBundle.getBundle("bundle", locale);
                }
            }
            catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            }
        }
        mainUI = new MainUI(stage, locale, bundle);
        mainUI.display();

    }

    @Override
    public void stop() {
        mainUI.cleanup();
    }
}
