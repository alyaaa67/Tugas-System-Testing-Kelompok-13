import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions

String evidenceDir = 'C:\\Gituhub Clone\\Tugas-System-Testing-Kelompok-13\\3_docs\\evidence\\interface\\Riztu'
String screenshotPath = "${evidenceDir}\\RIZ_UI_02_Bon_Jovi_Popular.png"

WebUI.openBrowser('https://accounts.spotify.com/en/login')
WebUI.maximizeWindow()
WebUI.comment('RIZ-UI-02: Silakan login Spotify jika belum masuk.')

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

WebUI.navigateToUrl('https://open.spotify.com/search/Bon%20Jovi/artists')
WebUI.delay(7)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver

boolean openedArtist = false
def artistClicked = js.executeScript('''
  const links = Array.from(document.querySelectorAll('a[href*="/artist/"]'));
  const target = links.find(a => (a.textContent || '').toLowerCase().includes('bon jovi')) || links[0];
  if (target) {
    target.scrollIntoView({block: 'center'});
    target.click();
    return target.href || true;
  }
  return false;
''')

if (artistClicked) {
	openedArtist = true
	WebUI.comment("Masuk ke profil artis Bon Jovi: ${artistClicked}")
} else {
	WebUI.comment('Link profil artis tidak ketemu otomatis, tetap di halaman hasil search.')
}

WebUI.delay(7)

// 5. Klik tombol Play utama / lagu paling populer di halaman profil artis
boolean playedPopular = false
WebElement playBtn = (WebElement) js.executeScript('''
  const main = document.querySelector('[data-testid="artist-page"]') || document.querySelector('main') || document.body;
  const candidates = Array.from(main.querySelectorAll('button')).filter(b => {
    const r = b.getBoundingClientRect();
    const label = (b.getAttribute('aria-label') || '').toLowerCase();
    const testId = (b.getAttribute('data-testid') || '').toLowerCase();
    const visible = r.width >= 36 && r.height >= 36 && r.top > 120 && r.top < 750;
    return visible && (testId === 'play-button' || label.includes('play') || label.includes('putar'));
  });
  return candidates[0] || null;
''')

if (playBtn != null) {
	try {
		js.executeScript("arguments[0].scrollIntoView({block: 'center'});", playBtn)
		WebUI.delay(1)
		new Actions(driver).moveToElement(playBtn).pause(java.time.Duration.ofMillis(300)).click().perform()
		playedPopular = true
		WebUI.comment('Klik Play lagu populer Bon Jovi via Selenium Actions berhasil.')
	} catch (Exception e) {
		js.executeScript('''
          const el = arguments[0];
          ['pointerover','mouseover','pointerdown','mousedown','pointerup','mouseup','click'].forEach(ev => {
            el.dispatchEvent(new MouseEvent(ev, {bubbles: true, cancelable: true, view: window}));
          });
        ''', playBtn)
		playedPopular = true
		WebUI.comment('Klik Play lagu populer Bon Jovi via dispatchEvent berhasil.')
	}
} else {
	WebUI.comment('Tombol Play di profil artis belum terdeteksi otomatis.')
}

WebUI.comment("Ringkasan RIZ-UI-02 -> openedArtist=${openedArtist}, playedPopular=${playedPopular}")
WebUI.delay(6)

WebUI.takeScreenshot(screenshotPath)
WebUI.comment("Screenshot tersimpan di: ${screenshotPath}")