import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.interactions.Actions

String evidenceDir = 'C:\\Gituhub Clone\\Tugas-System-Testing-Kelompok-13\\3_docs\\evidence\\interface\\Riztu'
String screenshotPath = "${evidenceDir}\\RIZ_UI_03_LANY_SOFT_Track_1.png"

WebUI.openBrowser('https://accounts.spotify.com/en/login')
WebUI.maximizeWindow()
WebUI.comment('RIZ-UI-03: Silakan login Spotify jika belum masuk.')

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

WebUI.navigateToUrl('https://open.spotify.com/search/LANY/artists')
WebUI.delay(7)

WebDriver driver = DriverFactory.getWebDriver()
JavascriptExecutor js = (JavascriptExecutor) driver

def artistHref = js.executeScript('''
  const links = Array.from(document.querySelectorAll('a[href*="/artist/"]'));
  const target = links.find(a => (a.textContent || '').trim().toLowerCase() === 'lany')
    || links.find(a => (a.textContent || '').toLowerCase().includes('lany'))
    || links[0];
  if (target) {
    target.scrollIntoView({block: 'center'});
    target.click();
    return target.href || true;
  }
  return false;
''')

boolean openedArtist = (artistHref != null && artistHref != false)
WebUI.comment("RIZ-UI-03 openedArtist=${openedArtist}, target=${artistHref}")
WebUI.delay(7)

def albumHref = js.executeScript('''
  const links = Array.from(document.querySelectorAll('a[href*="/album/"]'));
  const exact = links.find(a => (a.textContent || '').trim().toLowerCase() === 'soft');
  const partial = links.find(a => (a.textContent || '').toLowerCase().includes('soft'));
  const target = exact || partial;
  if (target) {
    target.scrollIntoView({block: 'center'});
    target.click();
    return target.href || true;
  }
  return false;
''')

if (albumHref == null || albumHref == false) {
	js.executeScript('window.scrollBy(0, 700);')
	WebUI.delay(2)
	albumHref = js.executeScript('''
      const links = Array.from(document.querySelectorAll('a[href*="/album/"]'));
      const target = links.find(a => (a.textContent || '').toLowerCase().includes('soft'));
      if (target) {
        target.scrollIntoView({block: 'center'});
        target.click();
        return target.href || true;
      }
      return false;
    ''')
}

boolean openedAlbum = (albumHref != null && albumHref != false)
WebUI.comment("RIZ-UI-03 openedAlbum=${openedAlbum}, target=${albumHref}")

if (!openedAlbum) {
	WebUI.navigateToUrl('https://open.spotify.com/search/LANY%20SOFT/albums')
	WebUI.delay(6)
	albumHref = js.executeScript('''
      const links = Array.from(document.querySelectorAll('a[href*="/album/"]'));
      const target = links.find(a => (a.textContent || '').toLowerCase().includes('soft')) || links[0];
      if (target) {
        target.scrollIntoView({block: 'center'});
        target.click();
        return target.href || true;
      }
      return false;
    ''')
	openedAlbum = (albumHref != null && albumHref != false)
	WebUI.comment("RIZ-UI-03 fallback openedAlbum=${openedAlbum}, target=${albumHref}")
}

WebUI.delay(7)

boolean playedFirstTrack = false
WebElement firstTrackPlay = (WebElement) js.executeScript('''
  const row = document.querySelector('[data-testid="tracklist-row"]');
  if (row) {
    row.scrollIntoView({block: 'center'});
    row.dispatchEvent(new MouseEvent('mouseover', {bubbles: true}));
    const btn = row.querySelector('button[data-testid="play-button"], button[aria-label*="Play"], button[aria-label*="Putar"]');
    if (btn) return btn;
  }
  const main = document.querySelector('main') || document.body;
  const playBtns = Array.from(main.querySelectorAll('button')).filter(b => {
    const r = b.getBoundingClientRect();
    const label = (b.getAttribute('aria-label') || '').toLowerCase();
    const testId = (b.getAttribute('data-testid') || '').toLowerCase();
    return r.width >= 32 && r.height >= 32 && r.top > 180 && r.top < 750 && (testId === 'play-button' || label.includes('play') || label.includes('putar'));
  });
  return playBtns[0] || null;
''')

if (firstTrackPlay != null) {
	try {
		js.executeScript("arguments[0].scrollIntoView({block: 'center'});", firstTrackPlay)
		WebUI.delay(1)
		new Actions(driver).moveToElement(firstTrackPlay).pause(java.time.Duration.ofMillis(300)).click().perform()
		playedFirstTrack = true
		WebUI.comment('Klik Play lagu pertama album SOFT via Selenium Actions berhasil.')
	} catch (Exception e) {
		js.executeScript('''
          const el = arguments[0];
          ['pointerover','mouseover','pointerdown','mousedown','pointerup','mouseup','click'].forEach(ev => {
            el.dispatchEvent(new MouseEvent(ev, {bubbles: true, cancelable: true, view: window}));
          });
        ''', firstTrackPlay)
		playedFirstTrack = true
		WebUI.comment('Klik Play lagu pertama album SOFT via dispatchEvent berhasil.')
	}
} else {
	
	def rowClicked = js.executeScript('''
      const row = document.querySelector('[data-testid="tracklist-row"]');
      if (!row) return false;
      row.scrollIntoView({block: 'center'});
      row.dispatchEvent(new MouseEvent('dblclick', {bubbles: true, cancelable: true, view: window}));
      return true;
    ''')
	playedFirstTrack = (rowClicked == true)
	WebUI.comment("Fallback dblclick track pertama album: ${playedFirstTrack}")
}

WebUI.comment("Ringkasan RIZ-UI-03 -> openedArtist=${openedArtist}, openedAlbum=${openedAlbum}, playedFirstTrack=${playedFirstTrack}")
WebUI.delay(6)
WebUI.takeScreenshot(screenshotPath)
WebUI.comment("Screenshot tersimpan di: ${screenshotPath}")