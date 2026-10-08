package edu.curtin;

import edu.curtin.shortcuts.ShortcutsGrammarLexer;
import edu.curtin.shortcuts.ShortcutsGrammarParser;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser
{
    private List<Shortcut> shortcutList = new ArrayList<>();
    private IAppService appService;

    public Parser(IAppService appService) {
        this.appService = appService;
    }

    public void parse(String filename) {
        String dslText = "";

        try {
            dslText = Files.readString(Path.of(filename));
        } catch (IOException e) {
            System.err.println("Could not open file " + filename);
        }

        ShortcutsGrammarLexer lexer = new ShortcutsGrammarLexer(CharStreams.fromString(dslText));
        ShortcutsGrammarParser parser = new ShortcutsGrammarParser(new CommonTokenStream(lexer));
        ShortcutsGrammarParser.Shortcut_listContext shortcutsListContext = parser.shortcut_list();

        for (ShortcutsGrammarParser.ShortcutContext shortcutContext : shortcutsListContext.shortcut()) {
            Shortcut shortcut = new Shortcut();

            //https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/input/KeyCombination.html
            String sequence = toString(shortcutContext.sequence);
            KeyCombination keyCombination = KeyCombination.valueOf(sequence);
            shortcut.setKeyCombination(keyCombination);
            //end

            String operation = toString(shortcutContext.operation);
            shortcut.setOperation(operation);

            String text = unquote(shortcutContext.string);
            shortcut.setText(text);

            String positionText =  toString(shortcutContext.position).toLowerCase();
            int position = 0;

            switch (positionText) {
                case "at caret":
                    position = appService.getCaretPosition();
                    break;
                case "at start of line":
                    position = appService.getStartOfCurLine();
                    break;
                default:
                    break;
            }

            shortcut.setPosition(position);
            shortcutList.add(shortcut);

        }
    }

    public List<Shortcut> getShortcutList()
    {
        return  shortcutList;
    }

    public void printInfo() {
        for (Shortcut shortcut : shortcutList) {
            System.out.println(shortcut.getKeyCombination());
            System.out.println(shortcut.getOperation());
            System.out.println(shortcut.getText());
            System.out.println(shortcut.getPosition());
        }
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
