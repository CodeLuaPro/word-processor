package edu.curtin;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class MainUI implements IAppService
{
    public final int FONT_SIZE = 20;
    private TextArea textArea = new TextArea();
    ToolBar toolBar = new ToolBar();
    private Stage stage;

    private List<IButtonHandler> buttonHandlers = new ArrayList<>();

    public MainUI(Stage stage) {
        this.stage = stage;
    }

    public void display() {
        stage.setTitle("Text Editor");
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        // Create toolbar
        Button btn1 = new Button("Button1");
        Button btn2 = new Button("Button2");
        Button btn3 = new Button("Button3");
        toolBar = new ToolBar(btn1, btn2, btn3);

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

        // TextArea event handlers & caret positioning.
        textArea.textProperty().addListener((object, oldValue, newValue) ->
        {
            System.out.println("caret position is " + textArea.getCaretPosition() +
                    "; text is\n---\n" + newValue + "\n---\n");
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

    }

    @Override
    public void registerFnKeyHandler(IFnKeyHandler fnKeyHandler)
    {

    }

    @Override
    public String getFullText()
    {
        return "";
    }

    @Override
    public int getCaretPosition()
    {
        return 0;
    }

    @Override
    public int[] getSelectionRange()
    {
        return new int[0];
    }
}
