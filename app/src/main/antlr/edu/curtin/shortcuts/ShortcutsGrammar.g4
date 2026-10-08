grammar ShortcutsGrammar;

shortcut_list
    : shortcut+
    ;

shortcut
    : sequence=SHORTCUT_SEQUENCE '=' operation=(INSERT|DELETE) string=STRING position=(LINE_START|AT_CARET)
    ;

AT_CARET : 'at caret';
LINE_START : 'at start of line';
INSERT : 'insert';
DELETE : 'delete';
STRING : '"' ~["]* '"';
WHITESPACE : [ \t\n\r]+ -> skip;
SHORTCUT_CONT : '+' [a-zA-Z]+;
SHORTCUT_SEQUENCE : [a-zA-Z]+ SHORTCUT_CONT*;