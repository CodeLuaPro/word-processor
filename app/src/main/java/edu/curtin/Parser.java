package edu.curtin;

import edu.curtin.shortcuts.ShortcutsGrammarLexer;
import edu.curtin.shortcuts.ShortcutsGrammarParser;
import javafx.scene.input.KeyCombination;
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
            System.err.println(bundle.getString("parser_error_file_open") + " " + filename);
        }

        ShortcutsGrammarLexer lexer = new ShortcutsGrammarLexer(CharStreams.fromString(dslText));
        ShortcutsGrammarParser parser = new ShortcutsGrammarParser(new CommonTokenStream(lexer));
        ShortcutsGrammarParser.Shortcut_listContext shortcutsListContext = parser.shortcut_list();

        for (ShortcutsGrammarParser.ShortcutContext shortcutContext : shortcutsListContext.shortcut()) {
            Shortcut shortcut;

            //https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCombination.html
            String sequence = toString(shortcutContext.sequence);
            KeyCombination keyCombination = KeyCombination.valueOf(sequence);
            //end

            String operation = toString(shortcutContext.operation);


            String text = unquote(shortcutContext.string);


            String positionText =  toString(shortcutContext.position).toLowerCase();
            if (!positionText.equals("at start of line") && !positionText.equals("at caret")) {
                throw new IllegalArgumentException(bundle.getString("parser_error_incorrect_position"));
            }


            shortcut = switch (operation)
            {
                case "insert" -> new InsertShortcut(appService, bundle);
                case "delete" -> new DeleteShortcut(appService, bundle);
                default -> throw new IllegalStateException(bundle.getString("parser_error_incorrect_operation"));
            };

            shortcut.setText(text);
            shortcut.setOperation(operation);
            shortcut.setKeyCombination(keyCombination);
            shortcut.setPositionText(positionText);
            shortcutList.add((IShortcutHandler)shortcut);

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

    private static double toDouble(Token t)
    {
        return Double.parseDouble(t.getText());
    }

    private static int toInt(Token t)
    {
        return Integer.parseInt(t.getText());
    }

    private static boolean toBoolean(Token t)
    {
        return Boolean.parseBoolean(t.getText());
    }
}
