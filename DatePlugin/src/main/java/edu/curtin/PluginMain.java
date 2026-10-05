package edu.curtin;

public class PluginMain implements IPlugin, IButtonHandler
{

    public PluginMain() {

    }

    @Override
    public void start(IAppService appService)
    {
        appService.createButton("Insert Date", this);
        appService.registerButtonHandler(this);
    }

    @Override
    public void getString(String text)
    {

    }

    @Override
    public void buttonClicked()
    {
        System.out.println("Button clicked");
    }
}
