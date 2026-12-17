import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.Keys as Keys

String querySearch = 'a beautiful blur'

TestObject byXpath(String xpath) {
	TestObject to = new TestObject('custom_object')
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://open.spotify.com/search')

TestObject searchInput = byXpath("//input[@data-testid='search-input']")
WebUI.waitForElementVisible(searchInput, 20)

WebUI.sendKeys(searchInput, Keys.chord(Keys.TAB))
WebUI.click(searchInput)
WebUI.setText(searchInput, querySearch)
WebUI.sendKeys(searchInput, Keys.chord(Keys.ENTER))
WebUI.delay(3)

TestObject topResultLink = byXpath("(//a[contains(@href, '/album/') or contains(@href, '/track/')])[1]")
WebUI.waitForElementPresent(topResultLink, 15)
WebUI.sendKeys(topResultLink, Keys.chord(Keys.ENTER))
WebUI.delay(3)

WebUI.verifyTextPresent('(?i)' + querySearch, true)
WebUI.takeScreenshot()
WebUI.delay(2)
WebUI.closeBrowser()