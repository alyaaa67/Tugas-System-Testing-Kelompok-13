import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable
import org.openqa.selenium.Keys as Keys

TestObject byXpath(String name, String xpath) {
	TestObject to = new TestObject(name)
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

Map getPlaylistState(String playlistName, String track1, String track2) {
	Object res = WebUI.executeJavaScript('''
        const pName = (arguments[0] || '').toLowerCase();
        const t1 = (arguments[1] || '').toLowerCase();
        const t2 = (arguments[2] || '').toLowerCase();
        const pickUnique = (arr) => {
            const clean = arr.filter(r => !r.querySelector('[role="columnheader"]') && !r.querySelector('input'));
            return clean.filter(r => !clean.some(other => other !== r && other.contains(r)));
        };
        const rowsFrom = (container) => {
            const testidRows = Array.from(container.querySelectorAll('[data-testid="tracklist-row"]'));
            if (testidRows.length > 0) return pickUnique(testidRows);
            const roleRows = Array.from(container.querySelectorAll('[role="row"]')).filter(r => r.getAttribute('aria-rowindex') !== '1');
            return pickUnique(roleRows);
        };
        const formatState = (rows) => {
            const texts = rows.map(r => (r.textContent || '').toLowerCase());
            const has1 = Boolean(t1) && texts.some(t => t.includes(t1));
            const has2 = Boolean(t2) && texts.some(t => t.includes(t2));
            return rows.length + '|' + has1 + '|' + has2;
        };
        const tracklist = document.querySelector('[data-testid="playlist-tracklist"]');
        if (tracklist) {
            return formatState(rowsFrom(tracklist));
        }
        const grids = Array.from(document.querySelectorAll('[role="grid"]'));
        for (const g of grids) {
            const label = (g.getAttribute('aria-label') || '').toLowerCase();
            if (pName && label.includes(pName)) {
                return formatState(rowsFrom(g));
            }
        }
        const page = document.querySelector('section[data-testid="playlist-page"]') || document.querySelector('main');
        if (page) {
            const searchEl = Array.from(page.querySelectorAll('input')).find(inp => {
                const p = (inp.getAttribute('placeholder') || '').toLowerCase();
                return p.includes('songs') || p.includes('episodes') || p.includes('lagu') || inp.getAttribute('role') === 'searchbox';
            });
            const cutoff = searchEl || Array.from(page.querySelectorAll('h1, h2, h3, button')).find(el => {
                const t = (el.textContent || '').trim().toLowerCase();
                return t.includes("let's find something") || t === 'find more' || t === 'recommended' || t === 'disarankan' || t === 'cari lainnya';
            });
            let rawRows = Array.from(page.querySelectorAll('[data-testid="tracklist-row"]'));
            if (rawRows.length === 0) {
                rawRows = Array.from(page.querySelectorAll('[role="row"]')).filter(r => r.getAttribute('aria-rowindex') !== '1');
            }
            const rows = pickUnique(rawRows).filter(r => {
                if (cutoff) {
                    if (r.contains(cutoff) || cutoff.contains(r)) return false;
                    return (r.compareDocumentPosition(cutoff) & 4) !== 0;
                }
                return true;
            });
            return formatState(rows);
        }
        return '-1|false|false';
    ''', [playlistName, track1, track2])
	String raw = res != null ? res.toString() : ''
	if (!raw.contains('|')) {
		return [count: -1, hasTrack1: false, hasTrack2: false]
	}
	String[] parts = raw.split('\\|')
	if (parts.length < 3) {
		return [count: -1, hasTrack1: false, hasTrack2: false]
	}
	return [
		count: parts[0].isInteger() ? parts[0].toInteger() : -1,
		hasTrack1: parts[1] == 'true',
		hasTrack2: parts[2] == 'true'
	]
}

boolean checkPageTitle(String oldName, String newName) {
	Object res = WebUI.executeJavaScript('''
        const oldLower = (arguments[0] || '').toLowerCase();
        const newLower = (arguments[1] || '').toLowerCase();
        const titleEl = document.querySelector('section[data-testid="playlist-page"] [data-testid="entityTitle"], main [data-testid="entityTitle"], main h1');
        if (!titleEl) return false;
        const text = (titleEl.textContent || '').trim().toLowerCase();
        const stripped = newLower ? text.split(newLower).join('') : text;
        return Boolean(newLower && text.includes(newLower) && (!oldLower || !stripped.includes(oldLower)));
    ''', [oldName, newName])
	return Boolean.TRUE.equals(res)
}

boolean hasLibraryName(String targetName, String excludeName) {
	Object res = WebUI.executeJavaScript('''
        const target = (arguments[0] || '').toLowerCase();
        const exclude = (arguments[1] || '').toLowerCase();
        const stripExclude = (str) => exclude ? str.split(exclude).join('') : str;
        const isOutsideMain = (el) => !el.closest('main, section[data-testid="playlist-page"]');
        const els = Array.from(document.querySelectorAll('#Desktop_LeftSidebar_Id a, #Desktop_LeftSidebar_Id p, #Desktop_LeftSidebar_Id span, #Desktop_LeftSidebar_Id div, #Desktop_LeftSidebar_Id li, nav a, nav p, nav span, nav div, aside a, aside p, aside span, [role="listitem"], [data-testid="rootlist-item"]'));
        return els.some(el => {
            if (!isOutsideMain(el)) return false;
            const aria = stripExclude((el.getAttribute('aria-label') || '').toLowerCase());
            if (target && aria.includes(target)) return true;
            return Array.from(el.childNodes).some(n => {
                if (n.nodeType !== 3) return false;
                return target && stripExclude(n.textContent.toLowerCase()).includes(target);
            });
        });
    ''', [targetName, excludeName])
	return Boolean.TRUE.equals(res)
}

void scrollToHeader() {
	WebUI.executeJavaScript('''
        const titleEl = document.querySelector('section[data-testid="playlist-page"] [data-testid="entityTitle"], main [data-testid="entityTitle"], main h1');
        if (titleEl) {
            titleEl.scrollIntoView({block: 'start'});
        } else {
            window.scrollTo(0, 0);
        }
    ''', null)
	WebUI.delay(1)
}

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://open.spotify.com/')

TestObject userProfile = byXpath('userProfile', "//button[@data-testid='user-widget-link'] | //*[@data-testid='user-widget-avatar']")
WebUI.waitForElementVisible(userProfile, 120)
WebUI.delay(2)

String oldName = GlobalVariable.playlistName
String newName = GlobalVariable.playlistNameRev

String playlistResult = 'NOT_FOUND'
for (int i = 0; i < 8; i++) {
	Object res = WebUI.executeJavaScript('''
		const target = arguments[0];
		const excludeName = arguments[1];
		const isMatch = (text) => {
			const t = (text || '').trim();
			if (t === target) return true;
			return t.includes(target) && (!excludeName || !t.includes(excludeName));
		};
		const nodes = Array.from(document.querySelectorAll('a, p, span, div')).filter(el => {
			const r = el.getBoundingClientRect();
			if (r.width === 0 || r.height === 0) return false;
			return Array.from(el.childNodes).some(n => n.nodeType === 3 && isMatch(n.textContent));
		});
		if (!nodes.length) return 'NOT_FOUND';
		const el = nodes.find(n => (n.textContent || '').trim() === target) || nodes[0];
		el.scrollIntoView({block: 'center'});
		const row = el.closest('[role="listitem"], [role="row"], li, [data-testid="rootlist-item"]') || el.parentElement;
		const link = (row ? row.querySelector('a[href*="/playlist/"]') : null) || el.closest('a[href*="/playlist/"]');
		if (link && link.href) return link.href;
		const r = el.getBoundingClientRect();
		const topEl = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2) || el;
		topEl.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
		topEl.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
		topEl.click();
		return 'CLICKED';
	''', [oldName, newName])
	playlistResult = res != null ? res.toString() : 'NOT_FOUND'
	if (playlistResult != 'NOT_FOUND') {
		break
	}
	WebUI.delay(1)
}

if (playlistResult && playlistResult.startsWith('http')) {
	WebUI.navigateToUrl(playlistResult)
}
WebUI.delay(3)

if (!WebUI.getUrl().contains('/playlist/')) {
	TestObject playlistRow = byXpath('playlistRow', "//*[@role='listitem' or @role='row' or self::li][contains(normalize-space(.), '${oldName}')]")
	if (WebUI.waitForElementVisible(playlistRow, 5, FailureHandling.OPTIONAL)) {
		WebUI.click(playlistRow, FailureHandling.OPTIONAL)
		WebUI.delay(3)
	}
}

WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

Map beforeState = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 8; i++) {
	beforeState = getPlaylistState(oldName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
	if (beforeState.count == 2 && beforeState.hasTrack1 && beforeState.hasTrack2) {
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(beforeState.count, 2)
WebUI.verifyEqual(beforeState.hasTrack1, true)
WebUI.verifyEqual(beforeState.hasTrack2, true)

TestObject btnEditTitle = byXpath('btnEditTitle', "//*[@data-testid='entityTitle'] | //button[contains(@aria-label, 'Edit details')]")
TestObject inputName = byXpath('inputName', "//input[@data-testid='playlist-edit-details-name-input' or @placeholder='Add a name']")
WebUI.waitForElementVisible(btnEditTitle, 15)
WebUI.click(btnEditTitle, FailureHandling.OPTIONAL)
if (!WebUI.waitForElementVisible(inputName, 5, FailureHandling.OPTIONAL)) {
	WebUI.executeJavaScript('''
		const el = document.querySelector('section[data-testid="playlist-page"] [data-testid="entityTitle"], main [data-testid="entityTitle"], button[aria-label*="Edit details"], button[aria-label*="Edit detail"]');
		if (el) { el.click(); }
	''', null)
}

WebUI.waitForElementVisible(inputName, 15)
WebUI.clearText(inputName)
WebUI.setText(inputName, newName)
if (WebUI.getAttribute(inputName, 'value') != newName) {
	WebUI.sendKeys(inputName, Keys.chord(Keys.CONTROL, 'a'))
	WebUI.sendKeys(inputName, Keys.chord(Keys.BACK_SPACE))
	WebUI.setText(inputName, newName)
}

WebUI.executeJavaScript('''
	const saveBtn = document.querySelector('button[data-testid="playlist-edit-details-save-button"]')
		|| Array.from(document.querySelectorAll('button')).find(b => {
			const t = (b.textContent || '').trim().toLowerCase();
			return t === 'save' || t === 'simpan';
		});
	if (saveBtn) { saveBtn.click(); }
''', null)
WebUI.delay(2)

for (int i = 0; i < 10; i++) {
	if (checkPageTitle(oldName, newName) && hasLibraryName(newName, '') && !hasLibraryName(oldName, newName)) {
		break
	}
	WebUI.delay(1)
}

WebUI.verifyEqual(checkPageTitle(oldName, newName), true)
WebUI.verifyEqual(hasLibraryName(newName, ''), true)
WebUI.verifyEqual(hasLibraryName(oldName, newName), false)

Map midState = getPlaylistState(newName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
WebUI.verifyEqual(midState.count, 2)
WebUI.verifyEqual(midState.hasTrack1, true)
WebUI.verifyEqual(midState.hasTrack2, true)
scrollToHeader()
WebUI.takeScreenshot()

WebUI.refresh()
WebUI.waitForElementVisible(userProfile, 30)
WebUI.delay(3)
WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

Map afterState = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 8; i++) {
	afterState = getPlaylistState(newName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
	boolean titleOk = checkPageTitle(oldName, newName)
	boolean newInLib = hasLibraryName(newName, '')
	boolean oldInLib = hasLibraryName(oldName, newName)
	if (titleOk && newInLib && !oldInLib && afterState.count == 2 && afterState.hasTrack1 && afterState.hasTrack2) {
		break
	}
	WebUI.delay(1)
}

WebUI.verifyEqual(checkPageTitle(oldName, newName), true)
WebUI.verifyEqual(hasLibraryName(newName, ''), true)
WebUI.verifyEqual(hasLibraryName(oldName, newName), false)
WebUI.verifyEqual(afterState.count, 2)
WebUI.verifyEqual(afterState.hasTrack1, true)
WebUI.verifyEqual(afterState.hasTrack2, true)
scrollToHeader()
WebUI.takeScreenshot()