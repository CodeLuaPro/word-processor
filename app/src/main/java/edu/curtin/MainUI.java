package edu.curtin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.graalvm.polyglot.Context;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class MainUI implements IAppService
{
    public static final int FONT_SIZE = 20;
    public static final String DSL_FILE = "keymap.txt";

    private TextArea textArea = new TextArea();
    private ToolBar toolBar = new ToolBar();
    private Stage stage;
    private Locale locale;

    private LoadSaveUI loadSaveUI;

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

        // The parser is responsible for using the ANTLR parser. This object organises
        // the info obtained by ANTLR into custom objects.
        Parser parser = new Parser(this, bundle);
        parser.parse(DSL_FILE);

        // get all the shortcuts that the parser loaded from keymaps.txt
        shortcutHandlers = parser.getShortcutList();

        // Create toolbar
        Button saveBtn = new Button(bundle.getString("save_btn"));
        Button loadBtn = new Button(bundle.getString("load_btn"));
        Button loadPluginBtn = new Button(bundle.getString("load_plugin_btn"));
        Button loadScriptBtn = new Button(bundle.getString("load_script_btn"));
        toolBar = new ToolBar(saveBtn, loadBtn, loadPluginBtn, loadScriptBtn);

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
        saveBtn.setOnAction(event -> loadSaveUI.saveText(this));
        loadBtn.setOnAction(event -> loadSaveUI.loadText(this));
        loadPluginBtn.setOnAction(event -> loadSaveUI.showChoosePlugin(this));
        loadScriptBtn.setOnAction(event -> loadSaveUI.showChooseScript(this));

        // TextArea event handlers & caret positioning.
        textArea.textProperty().addListener((object, oldValue, newValue) ->
        {
                for (ITextHandler textHandler : textHandlers) {
                    textHandler.textChanged(newValue);
                }
        });

        // Example global keypress handler.
        scene.setOnKeyPressed(keyEvent ->
        {
            KeyCode key = keyEvent.getCode();
            boolean ctrl = keyEvent.isControlDown();
            boolean shift = keyEvent.isShiftDown();
            boolean alt = keyEvent.isAltDown();
            int keyCodeInt = key.getCode();

            // call all function key handlers and give them the key that was pressed
            // it is the responsibility of the handler to decide if the key is relevant
            if (keyCodeInt >= 112 && keyCodeInt <= 123) { // all F keys
                for (IFnKeyHandler fnKeyHandler : fnKeyHandlers) {
                    fnKeyHandler.fnKeyPressed(keyCodeInt);
                }
            }

            // call all shortcut handlers and decide if the combination matches their combination
            if (ctrl || shift || alt) {
                for (IShortcutHandler shortcut : shortcutHandlers) {
                    // looked up the "match" method here
                    // https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCodeCombination.html
                    if (shortcut.getKeyCombination().match(keyEvent)) {
                        shortcut.makeChanges();
                    }
                }
            }
        });

        stage.setScene(scene);
        stage.sizeToScene();
        stage.show();
    }

    // plugin creates a button and assigns itself as the event handler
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

    // this method is used by plugins to get input from a text box.
    @Override
    public String getInput(String title, String headerText)
    {
        var dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        return dialog.showAndWait().orElse(null);
    }

    public void cleanup() {
        loadSaveUI.closeContexts();
    }
}
