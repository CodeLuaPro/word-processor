package edu.curtin;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Locale;
import java.util.jar.JarFile;


/**
 * Example code for setting up a JavaFX GUI.
 */
public class Main extends Application
{
    public static void main(String[] args)
    {
        Application.launch(args);
    }


    @Override
    public void start(Stage stage)
    {
        Locale locale = Locale.getDefault();
        var localeString = getParameters().getNamed().get("locale");
        if (localeString != null)
        {
            try
            {
                locale = Locale.forLanguageTag(localeString);
            }
            catch (Exception e) {
                System.err.println(e.getMessage());
            }
        }
        MainUI mainUI = new MainUI(stage, locale);
        mainUI.display();

    }
}
