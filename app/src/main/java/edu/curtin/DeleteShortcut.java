package edu.curtin;

public class DeleteShortcut extends Shortcut implements IShortcutHandler
{

    public DeleteShortcut(IAppService appService)
    {
        super(appService);
    }

    @Override
    public void makeChanges()
    {
        System.out.println("Delete Shortcut");
    }
}
