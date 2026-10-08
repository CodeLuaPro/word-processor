package edu.curtin;

import org.graalvm.polyglot.Context;

public class ScriptContextBundle
{
    private Context context;
    private String content;

    public ScriptContextBundle(String content, Context context) {
        this.content = content;
        this.context = context;
    }

    public void execute() {
        context.eval("python", content);
    }
}
