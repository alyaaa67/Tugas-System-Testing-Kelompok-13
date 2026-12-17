import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.WebElement

String artistId = '49tQo2QULno7gxHutgccqF'

TestObject byXpath(String xpath) {
	TestObject to = new TestObject('custom_object')
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.callTestCase(findTestCase('Common/Login_Manual'), [:])

WebUI.navigateToUrl('https://open.spotify.com/artist/' + artistId)
WebUI.delay(4)

TestObject followBtn = byXpath("//div[@data-testid='action-bar-row']//button[normalize-space()='Follow']")
WebUI.waitForElementPresent(followBtn, 20)
WebElement followEl = WebUI.findWebElement(followBtn, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(followEl))
WebUI.delay(3)

TestObject followingBtn = byXpath("//div[@data-testid='action-bar-row']//button[normalize-space()='Following']")
WebUI.verifyElementPresent(followingBtn, 15)
WebUI.takeScreenshot()
WebUI.delay(2)


WebElement followingEl = WebUI.findWebElement(followingBtn, 10)
WebUI.executeJavaScript("arguments[0].click();", Arrays.asList(followingEl))
WebUI.delay(3)

WebUI.verifyElementPresent(followBtn, 15)
WebUI.takeScreenshot()
WebUI.delay(2)

WebUI.closeBrowser()