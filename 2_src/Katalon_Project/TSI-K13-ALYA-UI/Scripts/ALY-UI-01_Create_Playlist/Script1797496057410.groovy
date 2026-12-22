import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable

TestObject byXpath(String name, String xpath) {
	TestObject to = new TestObject(name)
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}


WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://open.spotify.com/')


TestObject btnCreate = byXpath('btnCreate', "//button[@aria-label='Create']")
WebUI.waitForElementVisible(btnCreate, 120)
WebUI.delay(2)

WebUI.executeJavaScript("""
    const closeCookie = document.querySelector('#onetrust-close-btn-container button, button[aria-label="Close"]');
    if (closeCookie) { closeCookie.click(); }
""", null)
WebUI.delay(1)


WebUI.click(btnCreate)
WebUI.delay(1)

WebUI.executeJavaScript("""
    const items = Array.from(document.querySelectorAll('button[role="menuitem"], [role="menuitem"]'));
    const playlistItem = items.find(el => el.textContent && el.textContent.toLowerCase().includes('playlist'));
    if (playlistItem) { playlistItem.click(); }
""", null)
WebUI.delay(3)


WebUI.executeJavaScript("""
    const el = document.querySelector('h1, [data-testid="entityTitle"], button[aria-label*="Edit details"]');
    if (el) { el.click(); }
""", null)
WebUI.delay(1)


TestObject inputName = byXpath('inputName', "//input[@data-testid='playlist-edit-details-name-input' or @placeholder='Add a name']")
WebUI.waitForElementVisible(inputName, 15)
WebUI.clearText(inputName)
WebUI.setText(inputName, GlobalVariable.playlistName)

WebUI.executeJavaScript("""
    const saveBtn = document.querySelector('button[data-testid="playlist-edit-details-save-button"]') 
        || Array.from(document.querySelectorAll('button')).find(b => b.textContent.trim() === 'Save');
    if (saveBtn) { saveBtn.click(); }
""", null)
WebUI.delay(2)


WebUI.verifyTextPresent(GlobalVariable.playlistName, false)
WebUI.takeScreenshot()