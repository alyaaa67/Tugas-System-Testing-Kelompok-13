import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions

String evidenceDir = 'C:\\Gituhub Clone\\Tugas-System-Testing-Kelompok-13\\3_docs\\evidence\\interface\\Riztu'
String screenshotPath = "${evidenceDir}\\RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png"

WebUI.openBrowser('https://accounts.spotify.com/en/login')
WebUI.maximizeWindow()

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

WebUI.navigateToUrl('https://open.spotify.com/search/Lucid%20Dreams%20Juice%20WRLD')
WebUI.delay(7)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver
boolean played = false

WebElement targetBtn = (WebElement) js.executeScript('''
  const headings = Array.from(document.querySelectorAll('a, p, span, div'));
  const lucid = headings.find(el => (el.textContent || '').trim() === 'Lucid Dreams' && el.getBoundingClientRect().width > 0);
  const buttons = Array.from(document.querySelectorAll('button')).filter(b => {
    const r = b.getBoundingClientRect();
    return r.width >= 40 && r.height >= 40 && r.top > 150 && r.top < 550 && r.left > 300 && r.left < 950;
  });
  if (lucid) {
    const lr = lucid.getBoundingClientRect();
    buttons.sort((a, b) => {
      const ar = a.getBoundingClientRect(), br = b.getBoundingClientRect();
      const da = Math.hypot(ar.left - lr.right, ar.top - lr.top);
      const db = Math.hypot(br.left - lr.right, br.top - lr.top);
      return da - db;
    });
  }
  return buttons[0] || null;
''')

if (targetBtn != null) {
	try {
		js.executeScript("arguments[0].scrollIntoView({block: 'center'});", targetBtn)
		WebUI.delay(1)
		new Actions(driver).moveToElement(targetBtn).pause(java.time.Duration.ofMillis(300)).click().perform()
		played = true
		WebUI.comment('Klik Play via Selenium Actions berhasil.')
	} catch (Exception e) {
		js.executeScript('''
          const el = arguments[0];
          ['pointerover','mouseover','pointerdown','mousedown','pointerup','mouseup','click'].forEach(ev => {
            el.dispatchEvent(new MouseEvent(ev, {bubbles: true, cancelable: true, view: window}));
          });
        ''', targetBtn)
		played = true
		WebUI.comment('Klik Play via dispatchEvent berhasil.')
	}
}

WebUI.comment("Status Play RIZ-UI-01: " + played)
WebUI.delay(5)

WebUI.takeScreenshot(screenshotPath)
WebUI.comment("Screenshot tersimpan di: ${screenshotPath}")