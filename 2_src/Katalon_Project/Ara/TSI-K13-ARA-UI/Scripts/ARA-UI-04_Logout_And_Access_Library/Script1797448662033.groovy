import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.WebElement

TestObject byXpath(String xpath) {
	TestObject to = new TestObject('custom_object')
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.callTestCase(findTestCase('Common/Login_Manual'), [:])

TestObject profileBtn = byXpath("//button[@data-testid='user-widget-link']")
WebUI.waitForElementPresent(profileBtn, 20)
WebElement profileEl = WebUI.findWebElement(profileBtn, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(profileEl))
WebUI.delay(2)

TestObject logoutBtn = byXpath("//button[@data-testid='user-widget-dropdown-logout'] | //*[@role='menuitem'][contains(., 'Log out') or contains(., 'Keluar')]")
WebUI.waitForElementPresent(logoutBtn, 15)
WebElement logoutEl = WebUI.findWebElement(logoutBtn, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(logoutEl))
WebUI.delay(4)

WebUI.navigateToUrl('https://open.spotify.com/collection/playlists')
WebUI.delay(3)
WebUI.refresh()
WebUI.delay(4)

TestObject loginBtn = byXpath("//button[@data-testid='login-button']")
WebUI.verifyElementPresent(loginBtn, 15)
WebUI.verifyTextNotPresent('Liked Songs', false)

WebUI.takeScreenshot()
WebUI.delay(2)
WebUI.closeBrowser()