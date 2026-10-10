package edu.curtin;

import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.graalvm.polyglot.Context;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.jar.JarFile;

public class LoadSaveUI
{
    private FileChooser fileChooser = new FileChooser();
    private Stage stage;
    private ResourceBundle bundle;
    private Dialog<String> encodingDialog;
    private List<Context> contexts =  new ArrayList<>();

    public LoadSaveUI(Stage stage, ResourceBundle bundle) {
        this.stage = stage;
        this.bundle = bundle;
    }

    // Obtained from the workshop 8 worksheet
    public void saveText(IAppService appService)
    {
        fileChooser.setTitle("Save Text");
        File f = fileChooser.showSaveDialog(stage);
        if (f != null)
        {
            String encoding = getEncoding();
            if (encoding != null) {
                try
                {
                    try (PrintWriter pw = new PrintWriter(f, Charset.forName(encoding))) {
                        pw.println(appService.getFullText());
                    }
                } catch (IOException e)
                {
                    new Alert(Alert.AlertType.ERROR, bundle.getString("error_saving_text"), ButtonType.OK).showAndWait();
                }
            }
        }
    }

    // Obtained from the workshop 8 worksheet
    public void loadText(IAppService appService)
    {
        fileChooser.setTitle("Load Text");
        File f = fileChooser.showOpenDialog(stage);
        if (f != null)
        {
            String encoding = getEncoding();
            if (encoding != null)
            {
                try
                {
                    // https://stackoverflow.com/questions/14169661/read-complete-file-without-using-loop-in-java
                    // answered by Evgeniy Dorofeev
                   String text = Files.readString(Paths.get(f.getAbsolutePath()), Charset.forName(encoding));
                   //end
                   appService.overwriteMainText(text);
                } catch (FileNotFoundException e)
                {
                    new Alert(Alert.AlertType.ERROR, bundle.getString("error_no_file_found"), ButtonType.OK).showAndWait();
                } catch (IOException e)
                {
                    new Alert(Alert.AlertType.ERROR, bundle.getString("error_loading_file"), ButtonType.OK).showAndWait();
                }
            }
        }
    }

    //Obtained from the workshop 8 worksheet
    private String getEncoding()
    {
        if(encodingDialog == null)
        {
            var encodingComboBox = new ComboBox<String>();
            var content = new FlowPane();
            encodingDialog = new Dialog<>();
            encodingDialog.setTitle("Choose Encoding");
            encodingDialog.getDialogPane().setContent(content);
            encodingDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            encodingDialog.setResultConverter(
                    btn -> (btn == ButtonType.OK) ? encodingComboBox.getValue() : null);

            content.setHgap(8);
            content.getChildren().setAll(new Label("encoding"), encodingComboBox);

            encodingComboBox.getItems().setAll("UTF-8", "UTF-16", "UTF-32");
            encodingComboBox.setValue("UTF-8");
        }
        return encodingDialog.showAndWait().orElse(null);
    }

    public void showChooseScript(IAppService appService)
    {
        fileChooser.setTitle(bundle.getString("choose_script_dialog_title"));
        File f = fileChooser.showOpenDialog(stage);
        if (f != null)
        {
            try
            {
                String content = Files.readString(Paths.get(f.toURI()));
                Context context = Context.newBuilder("python").allowAllAccess(true).build(); //NOPMD
                //suppressing this because I close all the contexts (see closeContexts())
                context.getBindings("python").putMember("appService", appService);
                context.eval("python", content);
                contexts.add(context);
            } catch (IOException e)
            {
                new Alert(Alert.AlertType.ERROR, bundle.getString("error_loading_File"), ButtonType.OK).showAndWait();
            }
        }
    }

    public void showChoosePlugin(IAppService appService)
    {
        fileChooser.setTitle(bundle.getString("choose_plugin_dialog_title"));
        File f = fileChooser.showOpenDialog(stage);

        if (f != null) {
            try
            {
                String pluginClassName = new JarFile(f)
                        .getManifest()
                        .getMainAttributes()
                        .getValue("Texteditor-Plugin-Main-Class");

                //Ignoring this PMD check because I close the class loader later in this function
                URLClassLoader classLoader = new URLClassLoader(new URL[]{f.toURI().toURL()}, //NOPMD
                        Main.class.getClassLoader());

                Class<?> cls = Class.forName(pluginClassName, true, classLoader);

                IPlugin plugin = (IPlugin) cls.getConstructor().newInstance();
                plugin.start(appService);
                classLoader.close();
            } catch (IOException | ClassNotFoundException | InstantiationException | InvocationTargetException |
                     IllegalAccessException | NoSuchMethodException | MissingResourceException e)
            {
                new Alert(Alert.AlertType.ERROR, bundle.getString("error_loading_file"), ButtonType.OK).showAndWait();
            }
        }
    }

    public void closeContexts() {
        //Ignoring this PMD check because I am closing the contexts here.
        for (Context context : contexts) { //NOPMD
            context.close();
        }
    }
}
