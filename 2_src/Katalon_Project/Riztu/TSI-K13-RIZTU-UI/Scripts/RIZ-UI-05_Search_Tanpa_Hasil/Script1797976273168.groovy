import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.By
import org.openqa.selenium.Keys
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions
import java.time.Duration

String evidenceDir = 'C:\\Gituhub Clone\\Tugas-System-Testing-Kelompok-13\\3_docs\\evidence\\interface\\Riztu'
String screenshotPath = evidenceDir + '\\RIZ_UI_05_Search_Tanpa_Hasil.png'
String randomQuery = 'xk9zqp_notfound_' + System.currentTimeMillis().toString().substring(7)

WebUI.openBrowser('https://accounts.spotify.com/en/login')
WebUI.maximizeWindow()
WebUI.comment('RIZ-UI-05: Silakan login Spotify jika belum masuk.')

int maxWaitSeconds = 120
int waited = 0
while (waited < maxWaitSeconds) {
	String currentUrl = WebUI.getUrl()
	if (currentUrl != null && currentUrl.contains('open.spotify.com') && !currentUrl.contains('accounts.spotify.com')) {
		break
	}
	WebUI.delay(2)
	waited += 2
}

WebUI.navigateToUrl('https://open.spotify.com/search')
WebUI.delay(6)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver
Actions actions = new Actions(driver)

String jsFindSearchInput = [
	'const inputs = Array.from(document.querySelectorAll(\'input\'));',
	'return inputs.find(i => {',
	'  const r = i.getBoundingClientRect();',
	'  const ph = (i.getAttribute(\'placeholder\') || \'\').toLowerCase();',
	'  const aria = (i.getAttribute(\'aria-label\') || \'\').toLowerCase();',
	'  const tid = (i.getAttribute(\'data-testid\') || \'\').toLowerCase();',
	'  return r.width > 80 && r.height > 20 && (ph.includes(\'search\') || ph.includes(\'cari\') || aria.includes(\'search\') || aria.includes(\'cari\') || tid.includes(\'search\'));',
	'}) || null;'
].join('\n')

WebElement searchInput = (WebElement) js.executeScript(jsFindSearchInput)
boolean typed = false

if (searchInput != null) {
	try {
		js.executeScript('arguments[0].scrollIntoView({block: \'center\'});', searchInput)
		actions.moveToElement(searchInput).click().perform()
		searchInput.sendKeys(Keys.chord(Keys.CONTROL, 'a'))
		searchInput.sendKeys(Keys.BACK_SPACE)
		searchInput.sendKeys(randomQuery)
		WebUI.delay(1)
		searchInput.sendKeys(Keys.ENTER)
		typed = true
		WebUI.comment('Berhasil ketik string acak & tekan ENTER: ' + randomQuery)
	} catch (Exception e) {
		WebUI.comment('Gagal input via Selenium, fallback ke URL search acak: ' + e.getMessage())
	}
}

if (!typed) {
	WebUI.navigateToUrl('https://open.spotify.com/search/' + randomQuery)
	WebUI.comment('Fallback navigasi ke search acak: ' + randomQuery)
}

WebUI.delay(6)

WebUI.takeScreenshot(screenshotPath)
WebUI.comment('Screenshot tersimpan di: ' + screenshotPath)
WebUI.closeBrowser()