package edu.curtin;

import edu.curtin.shortcuts.ShortcutsGrammarLexer;
import edu.curtin.shortcuts.ShortcutsGrammarParser;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class Parser
{
    private List<IShortcutHandler> shortcutList = new ArrayList<>();
    private IAppService appService;
    private ResourceBundle bundle;
    private Stage stage;

    public Parser(IAppService appService, ResourceBundle bundle, Stage stage) {
        this.appService = appService;
        this.bundle = bundle;
        this.stage = stage;
    }

    public void parse(String filename) {
        String dslText = "";

        try {
            dslText = Files.readString(Path.of(filename));
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, bundle.getString("error_reading_file"), ButtonType.OK).show();
        }

        ShortcutsGrammarLexer lexer = new ShortcutsGrammarLexer(CharStreams.fromString(dslText));
        ShortcutsGrammarParser parser = new ShortcutsGrammarParser(new CommonTokenStream(lexer));
        ShortcutsGrammarParser.Shortcut_listContext shortcutsListContext = parser.shortcut_list();

        for (ShortcutsGrammarParser.ShortcutContext shortcutContext : shortcutsListContext.shortcut()) {
            Shortcut shortcut = null;

            //https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCombination.html
            String sequence = toString(shortcutContext.sequence);
            KeyCombination keyCombination = KeyCombination.valueOf(sequence);
            //end

            String operation = toString(shortcutContext.operation);


            String text = unquote(shortcutContext.string);


            String positionText =  toString(shortcutContext.position).toLowerCase();
            if (!positionText.equals("at start of line") && !positionText.equals("at caret")) {
                new Alert(Alert.AlertType.ERROR, bundle.getString("parser_error_incorrect_position"), ButtonType.OK).showAndWait();
            }

            switch (operation) {
                case "insert":
                    shortcut = new InsertShortcut(appService, bundle);
                    break;
                case "delete":
                    shortcut = new DeleteShortcut(appService, bundle);
                    break;
                default:
                    new Alert(Alert.AlertType.ERROR, bundle.getString("parser_error_incorrect_operation"), ButtonType.OK).showAndWait();
            }

            if (shortcut != null) {
                shortcut.setText(text);
                shortcut.setOperation(operation);
                shortcut.setKeyCombination(keyCombination);
                shortcut.setPositionText(positionText);
                shortcutList.add((IShortcutHandler)shortcut);
            }


        }
    }

    public List<IShortcutHandler> getShortcutList()
    {
        return  shortcutList;
    }

    private static String unquote(Token t)
    {
        String s = t.getText();
        return s.substring(1, s.length() - 1);
    }

    private static String toString(Token t)
    {
        return t.getText();
    }
}
