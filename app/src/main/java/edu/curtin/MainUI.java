package edu.curtin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class MainUI implements IAppService
{
    public final int FONT_SIZE = 20;
    public final String DSL_FILE = "keymap.txt";

    private TextArea textArea = new TextArea();
    ToolBar toolBar = new ToolBar();
    private Stage stage;
    private FileChooser fileChooser = new FileChooser();
    private Locale locale;

    private LoadSaveUI loadSaveUI;

    private Parser parser;

    private List<ITextHandler> textHandlers = new ArrayList<>();

    private List<IFnKeyHandler> fnKeyHandlers = new ArrayList<>();
    private List<IButtonHandler> buttonHandlers = new ArrayList<>();
    private List<IShortcutHandler> shortcutHandlers = new ArrayList<>();
    private ResourceBundle bundle;

    public MainUI(Stage stage, Locale locale, ResourceBundle bundle) {
        this.stage = stage;
        this.locale = locale;
        loadSaveUI = new LoadSaveUI(stage, bundle);
        this.bundle = bundle;
    }

    public void display() {
        stage.setTitle(bundle.getString("program_title"));
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        parser = new Parser(this, bundle);
        try {
            parser.parse(DSL_FILE);
        }
        catch (Exception e) {
            System.err.println(bundle.getString("parser_error_grammar"));
        }

        shortcutHandlers = parser.getShortcutList();

        // Create toolbar
        Button save_btn = new Button(bundle.getString("save_btn"));
        Button load_btn = new Button(bundle.getString("load_btn"));
        Button load_plugin_btn = new Button(bundle.getString("load_plugin_btn"));
        Button load_script_btn = new Button(bundle.getString("load_script_btn"));
        toolBar = new ToolBar(save_btn, load_btn, load_plugin_btn, load_script_btn);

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
        save_btn.setOnAction(event -> loadSaveUI.saveText(this));
        load_btn.setOnAction(event -> loadSaveUI.loadText(this));
        load_plugin_btn.setOnAction(event -> loadSaveUI.showChoosePlugin(this));
        load_script_btn.setOnAction(event -> loadSaveUI.showChooseScript(this));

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

            if (keyCodeInt >= 112 && keyCodeInt <= 123) { // all F keys
                for (IFnKeyHandler fnKeyHandler : fnKeyHandlers) {
                    fnKeyHandler.fnKeyPressed(keyCodeInt);
                }
            }

            if (ctrl || shift || alt) {
                for (IShortcutHandler shortcut : shortcutHandlers) {
                    // looked up the "match" method here
                    // https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCodeCombination.html
                    if (shortcut.getKeyCombination().match(keyEvent)) {
                        shortcut.makeChanges();
                    }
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
    public int getStartOfCurLine() // Test this function
    {
        String text = textArea.getText();
        int caretPos =  textArea.getCaretPosition();
        return text.lastIndexOf("\n", caretPos-1)+1;
    }

    @Override
    public void setCaretPosition(int position)
    {
        textArea.positionCaret(position);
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
