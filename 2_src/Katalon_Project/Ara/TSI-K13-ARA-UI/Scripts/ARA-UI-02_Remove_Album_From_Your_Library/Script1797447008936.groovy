import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.WebElement

String albumId = '5w3zZsY4gg9M0L599NNmV2'
String albumTitle = 'a beautiful blur'

TestObject byXpath(String xpath) {
	TestObject to = new TestObject('custom_object')
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.callTestCase(findTestCase('Common/Login_Manual'), [:])

WebUI.navigateToUrl('https://open.spotify.com/collection/albums')
WebUI.delay(3)
WebUI.verifyTextPresent('(?i)' + albumTitle, true)
WebUI.navigateToUrl('https://open.spotify.com/album/' + albumId)
WebUI.delay(3)

TestObject removeButton = byXpath("//div[@data-testid='action-bar-row']//button[@data-testid='add-button' or contains(@aria-label, 'Remove from Your Library')]")
WebUI.waitForElementPresent(removeButton, 20)
WebElement removeEl = WebUI.findWebElement(removeButton, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(removeEl))
WebUI.delay(3)

WebUI.navigateToUrl('https://open.spotify.com/collection/albums')
WebUI.delay(3)
WebUI.refresh()
WebUI.delay(5)
WebUI.verifyTextNotPresent('(?i)' + albumTitle, true)

WebUI.navigateToUrl('https://open.spotify.com/search/a%20beautiful%20blur/albums')
WebUI.delay(4)
TestObject searchAlbumLink = byXpath("//a[contains(@href, '/album/" + albumId + "')]")
WebUI.verifyElementPresent(searchAlbumLink, 15)

WebUI.takeScreenshot()
WebUI.delay(2)
WebUI.closeBrowser()