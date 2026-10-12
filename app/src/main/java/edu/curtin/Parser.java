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

    public Parser(IAppService appService, ResourceBundle bundle) {
        this.appService = appService;
        this.bundle = bundle;
    }

    public void parse(String filename) {
        String dslText = "";

        try {
            dslText = Files.readString(Path.of(filename));
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, bundle.getString("error_reading_file"), ButtonType.OK).show();
        }

        // load ANTLR lexer and parser
        ShortcutsGrammarLexer lexer = new ShortcutsGrammarLexer(CharStreams.fromString(dslText));
        ShortcutsGrammarParser parser = new ShortcutsGrammarParser(new CommonTokenStream(lexer));
        ShortcutsGrammarParser.Shortcut_listContext shortcutsListContext = parser.shortcut_list();

        // iterate over all the shortcuts found by ANTLR
        for (ShortcutsGrammarParser.ShortcutContext shortcutContext : shortcutsListContext.shortcut()) {
            Shortcut shortcut = null;

            //https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCombination.html
            String sequence = toString(shortcutContext.sequence);
            KeyCombination keyCombination = KeyCombination.valueOf(sequence);
            //end

            // "insert" or "delete"
            String operation = toString(shortcutContext.operation);

            // the text to insert or delete
            String text = unquote(shortcutContext.string);

            // start of line or caret
            String positionText =  toString(shortcutContext.position).toLowerCase();
            // technically, this exception would never happen, because ANTLR would simply not load the program
            // if the grammar is incorrect.
            if (!positionText.equals("at start of line") && !positionText.equals("at caret")) {
                new Alert(Alert.AlertType.ERROR, bundle.getString("parser_error_incorrect_position"), ButtonType.OK).showAndWait();
            }

            // there are two different types of shortcuts: deletion and insertion.
            // I could have broken it down further into shortcuts that insert at line
            // and those that insert at caret, but that would add unnecessary complexity.
            switch (operation) {
                case "insert":
                    shortcut = new InsertShortcut(appService, bundle);
                    break;
                case "delete":
                    shortcut = new DeleteShortcut(appService, bundle);
                    break;
                default: // same here, ANTLR would simply not let the program run in the first place
                    new Alert(Alert.AlertType.ERROR, bundle.getString("parser_error_incorrect_operation"), ButtonType.OK).showAndWait();
            }

            // shortcut should never be null, but check just in case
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
