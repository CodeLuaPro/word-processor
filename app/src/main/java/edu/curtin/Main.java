package edu.curtin;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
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
        MainUI mainUI = new MainUI(stage);
        mainUI.display();
//        String pluginJarFile = "DatePlugin.jar";
//        try {
//            String pluginClassName = new JarFile(pluginJarFile)
//                    .getManifest()
//                    .getMainAttributes()
//                    .getValue("Texteditor-Plugin-Main-Class");
//
//            ClassLoader classLoader = new URLClassLoader(new URL[]{new File(pluginJarFile).toURI().toURL()},
//                    Main.class.getClassLoader());
//            Class<?> cls = Class.forName(pluginClassName, true, classLoader);
//
//            IPlugin plugin = (IPlugin) cls.getConstructor().newInstance();
//            plugin.start(mainUI);
//        } catch (IOException e)
//        {
//            System.err.println(e.getMessage());
//        } catch (ClassNotFoundException e)
//        {
//            throw new RuntimeException(e);
//        } catch (InvocationTargetException e)
//        {
//            throw new RuntimeException(e);
//        } catch (InstantiationException e)
//        {
//            throw new RuntimeException(e);
//        } catch (IllegalAccessException e)
//        {
//            throw new RuntimeException(e);
//        } catch (NoSuchMethodException e)
//        {
//            throw new RuntimeException(e);
//        }

    }
}
