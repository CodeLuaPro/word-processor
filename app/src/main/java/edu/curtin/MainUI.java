package edu.curtin;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.jar.JarFile;
import org.graalvm.polyglot.Context;

public class MainUI implements IAppService
{
    public final int FONT_SIZE = 20;
    private TextArea textArea = new TextArea();
    ToolBar toolBar = new ToolBar();
    private Stage stage;
    private FileChooser fileChooser = new FileChooser();
    private Locale locale;

    private Context context;

    private List<ITextHandler> textHandlers = new ArrayList<>();

    private List<IFnKeyHandler> fnKeyHandlers = new ArrayList<>();
    private List<IButtonHandler> buttonHandlers = new ArrayList<>();

    public MainUI(Stage stage, Locale locale) {
        this.stage = stage;
        this.locale = locale;
    }

    public void display() {
        stage.setTitle("Text Editor");
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        // Create toolbar
        Button btn1 = new Button("Button1");
        Button btn2 = new Button("Button2");
        Button btn3 = new Button("Button3");
        Button load_plugin_btn = new Button("Load plugin");
        Button load_script_btn = new Button("Load script");
        toolBar = new ToolBar(btn1, btn2, btn3, load_plugin_btn, load_script_btn);

        // Subtle user experience tweaks
        toolBar.setFocusTraversable(false);
        toolBar.getItems().forEach(btn -> btn.setFocusTraversable(false));
        textArea.setStyle(String.format(
                "-fx-font-family: 'monospace'; -fx-font-size: %d;",
                FONT_SIZE)); // Set the font

        // Add the main parts of the UI to the window.
        BorderPane mainBox = new BorderPane();
        mainBox.setTop(toolBar);
        mainBox.setCenter(textArea);
        Scene scene = new Scene(mainBox);

        // Button event handlers.
        btn1.setOnAction(event -> showDialog1());
        btn2.setOnAction(event -> showDialog2());
        btn3.setOnAction(event -> toolBar.getItems().add(new Button("ButtonN")));
        load_plugin_btn.setOnAction(event -> showChoosePlugin());
        load_script_btn.setOnAction(event -> showChooseScript());

        // TextArea event handlers & caret positioning.
        textArea.textProperty().addListener((object, oldValue, newValue) ->
        {
                for (ITextHandler textHandler : textHandlers) {
                    textHandler.textChanged(newValue);
                }
        });

        textArea.setText("This is some\ndemonstration text\nTry pressing F1, ctrl+b, ctrl+shift+b or alt+b.");
        textArea.selectRange(8, 16); // Select a range of text (and move the caret to the end)

        // Example global keypress handler.
        scene.setOnKeyPressed(keyEvent ->
        {
            // See the documentation for the KeyCode class to see all the available keys.

            KeyCode key = keyEvent.getCode();
            boolean ctrl = keyEvent.isControlDown();
            boolean shift = keyEvent.isShiftDown();
            boolean alt = keyEvent.isAltDown();
            int keyCodeInt = key.getCode();

            if (keyCodeInt >= 112 && keyCodeInt <= 123) {
                for (IFnKeyHandler fnKeyHandler : fnKeyHandlers) {
                    fnKeyHandler.fnKeyPressed(keyCodeInt);
                }
            }

            if(key == KeyCode.F1)
            {
                new Alert(Alert.AlertType.INFORMATION, "You pressed F1.", ButtonType.OK).showAndWait();
            }
            else if(ctrl && shift && key == KeyCode.B)
            {
                new Alert(Alert.AlertType.INFORMATION, "Your pressed ctrl+shift+B.", ButtonType.OK).showAndWait();
            }
            else if(ctrl && key == KeyCode.B)
            {
                new Alert(Alert.AlertType.INFORMATION, "You pressed ctrl+B.", ButtonType.OK).showAndWait();
            }
            else if(alt && key == KeyCode.B)
            {
                new Alert(Alert.AlertType.INFORMATION, "You pressed alt+b.", ButtonType.OK).showAndWait();
            }
        });

        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }

    private void showChooseScript()
    {
        fileChooser.setTitle("Choose script");
        File f = fileChooser.showOpenDialog(stage);
        if (f != null)
        {
            try
            {
                String content = Files.readString(Paths.get(f.toURI()));
                Context context = Context.newBuilder("python").allowAllAccess(true).build();
                context.getBindings("python").putMember("appService", this);
                context.eval("python", content);
            } catch (IOException e)
            {
                System.err.println(e);
            }
        }
    }

    private void showChoosePlugin()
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
                plugin.start(this);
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

    private void showDialog1()
    {
        // TextInputDialog is a subclass of Dialog that just presents a single text field.

        var dialog = new TextInputDialog();
        dialog.setTitle("Text entry dialog box");
        dialog.setHeaderText("Enter text");

        // 'showAndWait()' opens the dialog and waits for the user to press the 'OK' or 'Cancel' button. It returns an Optional, which is a whole other discussion, but we can call 'orElse(null)' on that to get the actual string entered if the user pressed 'OK', or null if the user pressed 'Cancel'.

        var inputStr = dialog.showAndWait().orElse(null);
        if(inputStr != null)
        {
            // Alert is another specialised dialog just for displaying a quick message.
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "You entered '" + inputStr + "'",
                    ButtonType.OK).showAndWait();
        }
    }

    private void showDialog2()
    {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("List of things");
        dialog.setHeaderText("Here's a list of things");

        Button addBtn = new Button("Add...");
        Button removeBtn = new Button("Remove...");  // You don't need to remove anything; it just looks nice in the demo!
        ToolBar toolBar = new ToolBar(addBtn, removeBtn);

        addBtn.setOnAction(event ->
                new Alert(Alert.AlertType.INFORMATION, "You pressed 'Add'.", ButtonType.OK).showAndWait());
        removeBtn.setOnAction(event ->
                new Alert(Alert.AlertType.INFORMATION, "You pressed 'Remove'.", ButtonType.OK).showAndWait());

        // 'ObservableList' is a list that's also an Observer Pattern subject, while 'ListView'
        // shows the list contents on-screen, and registers itself as an observer, so it knows
        // when the list changes.
        ObservableList<String> listModel = FXCollections.observableArrayList();
        ListView<String> listView = new ListView<>(listModel);
        for(int i = 0; i < 100; i++)
        {
            listModel.add("Item " + i);
        }

        BorderPane box = new BorderPane();
        box.setTop(toolBar);
        box.setCenter(new ScrollPane(listView));

        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.showAndWait();
    }

    @Override
    public void createButton(String text, IButtonHandler buttonHandler)
    {
        Button newBtn = new Button(text);
        toolBar.getItems().add(newBtn);
        newBtn.setOnAction(event -> buttonHandler.buttonClicked());
    }

    @Override
    public void registerButtonHandler(IButtonHandler buttonHandler) // unnecessary??
    {
        buttonHandlers.add(buttonHandler);
    }

    @Override
    public void registerTextHandler(ITextHandler textHandler)
    {
        textHandlers.add(textHandler);
    }

    @Override
    public void registerFnKeyHandler(IFnKeyHandler fnKeyHandler)
    {
        fnKeyHandlers.add(fnKeyHandler);
    }

    @Override
    public String getFullText()
    {
        return textArea.getText();
    }

    @Override
    public int getCaretPosition()
    {
        return textArea.getCaretPosition();
    }

    @Override
    public void setCaretPosition(int position)
    {

    }

    @Override
    public int[] getSelectionRange()
    {
        return new int[0];
    }

    @Override
    public void setSelectionRange(int start, int end)
    {
        textArea.selectRange(start, end);
    }

    @Override
    public Locale getLocale()
    {
        return locale;
    }

    @Override
    public void overwriteMainText(String text)
    {
        textArea.setText(text);
    }

    @Override
    public String getInput(String title, String headerText)
    {
        // TextInputDialog is a subclass of Dialog that just presents a single text field.

        var dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // 'showAndWait()' opens the dialog and waits for the user to press the 'OK' or 'Cancel' button. It returns an Optional, which is a whole other discussion, but we can call 'orElse(null)' on that to get the actual string entered if the user pressed 'OK', or null if the user pressed 'Cancel'.

        return dialog.showAndWait().orElse(null);
    }
}
