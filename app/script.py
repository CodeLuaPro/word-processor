import java
# basics of python OOP from here:
# https://www.w3schools.com/python/python_inheritance.asp
ITextHandler = type("edu.curtin.ITextHandler")

class EmojiScript(ITextHandler):
    def textChanged(self, text):
        if ":-)" in text:
            newText = text.replace(":-)", "😊")
            appService.overwriteMainText(newText)
# externally source code technically ends here, but does not include assignment-specific code

emojiScript = EmojiScript()
appService.registerTextHandler(emojiScript)
