import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.Keys as Keys
import org.openqa.selenium.WebElement

String albumId = '5w3zZsY4gg9M0L599NNmV2'
String albumTitle = 'a beautiful blur'

TestObject byXpath(String xpath) {
	TestObject to = new TestObject('custom_object')
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.callTestCase(findTestCase('Common/Login_Manual'), [:])

WebUI.navigateToUrl('https://open.spotify.com/search')
TestObject searchInput = byXpath("//input[@data-testid='search-input']")
WebUI.waitForElementVisible(searchInput, 20)
WebUI.setText(searchInput, albumTitle)
WebUI.sendKeys(searchInput, Keys.chord(Keys.ENTER))
WebUI.delay(2)
WebUI.navigateToUrl('https://open.spotify.com/search/a%20beautiful%20blur/albums')
WebUI.delay(3)

TestObject albumLink = byXpath("//a[contains(@href, '/album/" + albumId + "')]")
WebUI.waitForElementPresent(albumLink, 20)
WebElement albumEl = WebUI.findWebElement(albumLink, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(albumEl))
WebUI.delay(3)

TestObject saveButton = byXpath("//div[@data-testid='action-bar-row']//button[@data-testid='add-button' or contains(@aria-label, 'Save to Your Library')]")
WebUI.waitForElementPresent(saveButton, 20)
WebElement saveEl = WebUI.findWebElement(saveButton, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(saveEl))
WebUI.delay(3)

WebUI.navigateToUrl('https://open.spotify.com/collection/albums')
WebUI.delay(3)
WebUI.refresh()
WebUI.delay(5)
WebUI.verifyTextPresent('(?i)' + albumTitle, true)

WebUI.takeScreenshot()
WebUI.delay(2)
WebUI.closeBrowser()