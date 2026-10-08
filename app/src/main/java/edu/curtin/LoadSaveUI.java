package edu.curtin;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.graalvm.polyglot.Context;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.jar.JarFile;

public class LoadSaveUI
{
    FileChooser fileChooser = new FileChooser();
    private Stage stage;

    public LoadSaveUI(Stage stage) {
        this.stage = stage;
    }

    public void showChooseScript(IAppService appService)
    {
        fileChooser.setTitle("Choose script");
        File f = fileChooser.showOpenDialog(stage);
        if (f != null)
        {
            try
            {
                String content = Files.readString(Paths.get(f.toURI()));
                Context context = Context.newBuilder("python").allowAllAccess(true).build();
                context.getBindings("python").putMember("appService", appService);
                context.eval("python", content);
            } catch (IOException e)
            {
                System.err.println(e);
            }
        }
    }

    public void showChoosePlugin(IAppService appService)
    {
        fileChooser.setTitle("Choose plugin");
        File f = fileChooser.showOpenDialog(stage);
        if (f != null) {
            try
            {
                String pluginClassName = new JarFile(f)
                        .getManifest()
                        .getMainAttributes()
                        .getValue("Texteditor-Plugin-Main-Class");

                ClassLoader classLoader = new URLClassLoader(new URL[]{f.toURI().toURL()},
                        Main.class.getClassLoader());
                Class<?> cls = Class.forName(pluginClassName, true, classLoader);

                IPlugin plugin = (IPlugin) cls.getConstructor().newInstance();
                plugin.start(appService);
            } catch (IOException e)
            {
                System.err.println(e.getMessage());
            } catch (ClassNotFoundException | InstantiationException | InvocationTargetException |
                     IllegalAccessException | NoSuchMethodException e)
            {
                throw new RuntimeException(e);
            }
        }
    }
}
