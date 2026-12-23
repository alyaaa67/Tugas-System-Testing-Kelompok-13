import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions
import java.time.Duration

String evidenceDir = 'C:\\Gituhub Clone\\Tugas-System-Testing-Kelompok-13\\3_docs\\evidence\\interface\\Riztu'
String screenshotPath = evidenceDir + '\\RIZ_UI_04_LANY_Playback_Control.png'

WebUI.openBrowser('https://accounts.spotify.com/en/login')
WebUI.maximizeWindow()
WebUI.comment('RIZ-UI-04: Silakan login Spotify jika belum masuk.')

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

// 2. Search artis LANY lalu buka profilnya
WebUI.navigateToUrl('https://open.spotify.com/search/LANY/artists')
WebUI.delay(7)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver
Actions actions = new Actions(driver)

String jsOpenArtist = [
	'const links = Array.from(document.querySelectorAll(\'a[href*="/artist/"]\'));',
	'const target = links.find(a => (a.textContent || \'\').trim().toLowerCase() === \'lany\')',
	'  || links.find(a => (a.textContent || \'\').toLowerCase().includes(\'lany\'))',
	'  || links[0];',
	'if (!target) return null;',
	'target.scrollIntoView({block: \'center\'});',
	'target.click();',
	'return target.href || \'clicked\';'
].join('\n')

def artistHref = js.executeScript(jsOpenArtist)
WebUI.comment('RIZ-UI-04 artist=' + artistHref)
WebUI.delay(7)

def clickElementSafe = { WebElement el, String desc ->
	if (el == null) {
		WebUI.comment('Elemen tidak ketemu: ' + desc)
		return false
	}
	try {
		js.executeScript('arguments[0].scrollIntoView({block: \'center\'});', el)
		WebUI.delay(1)
		actions.moveToElement(el).pause(Duration.ofMillis(250)).click().perform()
		WebUI.comment('Berhasil klik (' + desc + ') via Actions.')
		return true
	} catch (Exception e) {
		js.executeScript([
			'const el = arguments[0];',
			'[\'pointerover\',\'mouseover\',\'pointerdown\',\'mousedown\',\'pointerup\',\'mouseup\',\'click\'].forEach(ev => {',
			'  el.dispatchEvent(new MouseEvent(ev, {bubbles: true, cancelable: true, view: window}));',
			'});'
		].join('\n'), el)
		WebUI.comment('Berhasil klik (' + desc + ') via dispatchEvent.')
		return true
	}
}

String jsRandomTrackBtn = [
	'const rows = Array.from(document.querySelectorAll(\'[data-testid="tracklist-row"]\'));',
	'if (rows.length > 0) {',
	'  const idx = Math.floor(Math.random() * Math.min(rows.length, 8));',
	'  const row = rows[idx];',
	'  row.scrollIntoView({block: \'center\'});',
	'  row.dispatchEvent(new MouseEvent(\'mouseover\', {bubbles: true}));',
	'  const btn = row.querySelector(\'button[data-testid="play-button"], button[aria-label*="Play"], button[aria-label*="Putar"]\');',
	'  if (btn) return btn;',
	'  return row;',
	'}',
	'const main = document.querySelector(\'main\') || document.body;',
	'const btns = Array.from(main.querySelectorAll(\'button\')).filter(b => {',
	'  const r = b.getBoundingClientRect();',
	'  const id = (b.getAttribute(\'data-testid\') || \'\').toLowerCase();',
	'  const lbl = (b.getAttribute(\'aria-label\') || \'\').toLowerCase();',
	'  return r.width >= 36 && r.height >= 36 && (id === \'play-button\' || lbl.includes(\'play\') || lbl.includes(\'putar\'));',
	'});',
	'return btns[0] || null;'
].join('\n')

String jsPlayerToggleBtn = [
	'const footer = document.querySelector(\'[data-testid="now-playing-bar"]\') || document.querySelector(\'footer\') || document.body;',
	'const btn = footer.querySelector(\'button[data-testid="control-button-playpause"]\')',
	'  || Array.from(footer.querySelectorAll(\'button\')).find(b => {',
	'       const lbl = (b.getAttribute(\'aria-label\') || \'\').toLowerCase();',
	'       const tid = (b.getAttribute(\'data-testid\') || \'\').toLowerCase();',
	'       return tid.includes(\'playpause\') || lbl.includes(\'pause\') || lbl.includes(\'jeda\') || lbl.includes(\'play\') || lbl.includes(\'putar\');',
	'     });',
	'return btn || null;'
].join('\n')

String jsPlayerNextBtn = [
	'const footer = document.querySelector(\'[data-testid="now-playing-bar"]\') || document.querySelector(\'footer\') || document.body;',
	'const btn = footer.querySelector(\'button[data-testid="control-button-skip-forward"]\')',
	'  || Array.from(footer.querySelectorAll(\'button\')).find(b => {',
	'       const lbl = (b.getAttribute(\'aria-label\') || \'\').toLowerCase();',
	'       const tid = (b.getAttribute(\'data-testid\') || \'\').toLowerCase();',
	'       return tid.includes(\'skip-forward\') || lbl.includes(\'next\') || lbl.includes(\'berikutnya\');',
	'     });',
	'return btn || null;'
].join('\n')

WebElement randomTarget = (WebElement) js.executeScript(jsRandomTrackBtn)
clickElementSafe(randomTarget, 'Play lagu LANY random')
WebUI.delay(4)

WebElement pauseBtn = (WebElement) js.executeScript(jsPlayerToggleBtn)
clickElementSafe(pauseBtn, 'Pause')
WebUI.delay(2)

WebElement playAgainBtn = (WebElement) js.executeScript(jsPlayerToggleBtn)
clickElementSafe(playAgainBtn, 'Play lagi')
WebUI.delay(3)

WebElement nextBtn = (WebElement) js.executeScript(jsPlayerNextBtn)
clickElementSafe(nextBtn, 'Next')
WebUI.delay(4)

WebUI.takeScreenshot(screenshotPath)
WebUI.comment('Screenshot tersimpan di: ' + screenshotPath)
WebUI.closeBrowser()