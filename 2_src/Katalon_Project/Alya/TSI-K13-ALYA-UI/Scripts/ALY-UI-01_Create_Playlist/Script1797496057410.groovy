import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable

TestObject byXpath(String name, String xpath) {
	TestObject to = new TestObject(name)
	to.addProperty('xpath', ConditionType.EQUALS, xpath)
	return to
}

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://open.spotify.com/')

TestObject userProfile = byXpath('userProfile', "//button[@data-testid='user-widget-link'] | //*[@data-testid='user-widget-avatar']")
WebUI.waitForElementVisible(userProfile, 120)
WebUI.delay(2)

TestObject btnCreate = byXpath('btnCreate', "//button[@aria-label='Create' or contains(@aria-label, 'Create')]")
WebUI.waitForElementVisible(btnCreate, 15)
WebUI.delay(1)

WebUI.executeJavaScript('''
	const closeCookie = document.querySelector('#onetrust-close-btn-container button, #onetrust-accept-btn-handler');
	if (closeCookie) { closeCookie.click(); }
''', null)
WebUI.delay(1)

boolean playlistOpened = false
for (int attempt = 0; attempt < 3; attempt++) {
	if (WebUI.getUrl().contains('/playlist/')) {
		playlistOpened = true
		break
	}
	boolean menuVisible = Boolean.TRUE.equals(WebUI.executeJavaScript('''
		const byId = document.querySelector('#listrow-title-global-create-playlist');
		if (byId) {
			const r = byId.getBoundingClientRect();
			if (r.width > 0 && r.height > 0) return true;
		}
		const menus = Array.from(document.querySelectorAll('[data-testid="context-menu"], [role="menu"]'));
		return menus.some(m => {
			const r = m.getBoundingClientRect();
			return r.width > 0 && r.height > 0;
		});
	''', null))
	if (!menuVisible) {
		if (attempt == 0) {
			WebUI.click(btnCreate, FailureHandling.OPTIONAL)
		} else {
			WebUI.enhancedClick(btnCreate, FailureHandling.OPTIONAL)
		}
		WebUI.delay(2)
	}
	String markResult = 'NOT_FOUND'
	for (int w = 0; w < 6; w++) {
		if (WebUI.getUrl().contains('/playlist/')) {
			playlistOpened = true
			break
		}
		Object res = WebUI.executeJavaScript('''
			document.querySelectorAll('[data-katalon-create-playlist]').forEach(el => el.removeAttribute('data-katalon-create-playlist'));
			const byId = document.querySelector('#listrow-title-global-create-playlist');
			let target = null;
			if (byId) {
				const r = byId.getBoundingClientRect();
				if (r.width > 0 && r.height > 0) {
					target = byId.closest('button, [role="menuitem"], a') || byId;
				}
			}
			if (!target) {
				const items = Array.from(document.querySelectorAll('button[role="menuitem"], [role="menuitem"], [data-testid="context-menu"] button, [role="menu"] button, [data-testid="context-menu"] li, [role="menu"] li'));
				target = items.find(el => {
					const r = el.getBoundingClientRect();
					if (r.width === 0 || r.height === 0) return false;
					const text = (el.textContent || '').toLowerCase();
					return (text.includes('playlist') || text.includes('create a playlist')) && !text.includes('blend') && !text.includes('folder') && !text.includes('jam');
				});
			}
			if (!target) return 'NOT_FOUND';
			target.scrollIntoView({block: 'center'});
			target.setAttribute('data-katalon-create-playlist', 'true');
			return 'FOUND';
		''', null)
		markResult = res != null ? res.toString() : 'NOT_FOUND'
		if (markResult == 'FOUND') {
			break
		}
		WebUI.delay(1)
	}
	if (playlistOpened) {
		break
	}
	if (markResult == 'FOUND') {
		TestObject menuPlaylist = byXpath('menuPlaylist', "//*[@data-katalon-create-playlist='true']")
		WebUI.click(menuPlaylist, FailureHandling.OPTIONAL)
		for (int p = 0; p < 6; p++) {
			if (WebUI.getUrl().contains('/playlist/')) {
				playlistOpened = true
				break
			}
			WebUI.delay(1)
		}
		if (!playlistOpened) {
			WebUI.executeJavaScript('''
				const el = document.querySelector('[data-katalon-create-playlist="true"]');
				if (el) {
					const r = el.getBoundingClientRect();
					if (r.width > 0 && r.height > 0) {
						el.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
						el.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
						el.click();
					}
				}
			''', null)
			for (int p = 0; p < 10; p++) {
				if (WebUI.getUrl().contains('/playlist/')) {
					playlistOpened = true
					break
				}
				WebUI.delay(1)
			}
		}
	}
	if (playlistOpened) {
		break
	}
}

WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

TestObject btnEditTitle = byXpath('btnEditTitle', "//*[@data-testid='entityTitle'] | //button[contains(@aria-label, 'Edit details')]")
WebUI.waitForElementVisible(btnEditTitle, 15)
WebUI.click(btnEditTitle)
WebUI.delay(1)

TestObject inputName = byXpath('inputName', "//input[@data-testid='playlist-edit-details-name-input' or @placeholder='Add a name']")
WebUI.waitForElementVisible(inputName, 15)
WebUI.clearText(inputName)
WebUI.setText(inputName, GlobalVariable.playlistName)

WebUI.executeJavaScript('''
	const saveBtn = document.querySelector('button[data-testid="playlist-edit-details-save-button"]')
		|| Array.from(document.querySelectorAll('button')).find(b => b.textContent.trim() === 'Save');
	if (saveBtn) { saveBtn.click(); }
''', null)
WebUI.delay(2)

String playlistName = GlobalVariable.playlistName
boolean titleUpdated = false
for (int i = 0; i < 8; i++) {
	Object res = WebUI.executeJavaScript('''
		const target = (arguments[0] || '').toLowerCase();
		const titleEl = document.querySelector('section[data-testid="playlist-page"] [data-testid="entityTitle"], main [data-testid="entityTitle"], main h1');
		return Boolean(titleEl && (titleEl.textContent || '').toLowerCase().includes(target));
	''', [playlistName])
	if (Boolean.TRUE.equals(res)) {
		titleUpdated = true
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(titleUpdated, true)

boolean inLibrary = false
for (int i = 0; i < 8; i++) {
	Object res = WebUI.executeJavaScript('''
		const target = (arguments[0] || '').toLowerCase();
		const isOutsideMain = (el) => !el.closest('main, section[data-testid="playlist-page"]');
		const els = Array.from(document.querySelectorAll('#Desktop_LeftSidebar_Id a, #Desktop_LeftSidebar_Id p, #Desktop_LeftSidebar_Id span, #Desktop_LeftSidebar_Id div, #Desktop_LeftSidebar_Id li, nav a, nav p, nav span, nav div, aside a, aside p, aside span, [role="listitem"], [data-testid="rootlist-item"]'));
		return els.some(el => {
			if (!isOutsideMain(el)) return false;
			const aria = (el.getAttribute('aria-label') || '').toLowerCase();
			if (aria.includes(target)) return true;
			return Array.from(el.childNodes).some(n => n.nodeType === 3 && n.textContent.toLowerCase().includes(target));
		});
	''', [playlistName])
	if (Boolean.TRUE.equals(res)) {
		inLibrary = true
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(inLibrary, true)

Object trackCountObj = WebUI.executeJavaScript('''
	const isTrackRow = (r) => r.getAttribute('aria-rowindex') !== '1' && !r.querySelector('input');
	const tracklist = document.querySelector('[data-testid="playlist-tracklist"]');
	if (tracklist) {
		return Array.from(tracklist.querySelectorAll('[data-testid="tracklist-row"], [role="row"]')).filter(isTrackRow).length;
	}
	const page = document.querySelector('section[data-testid="playlist-page"]') || document.querySelector('main');
	if (!page) return -1;
	const searchEl = Array.from(page.querySelectorAll('input')).find(inp => {
		const p = (inp.getAttribute('placeholder') || '').toLowerCase();
		return p.includes('songs') || p.includes('episodes') || p.includes('lagu') || inp.getAttribute('role') === 'searchbox';
	});
	const cutoff = searchEl || Array.from(page.querySelectorAll('h1, h2, h3, button')).find(el => {
		const t = (el.textContent || '').trim().toLowerCase();
		return t.includes("let's find something") || t === 'find more' || t === 'recommended' || t === 'disarankan' || t === 'cari lainnya';
	});
	const rows = Array.from(page.querySelectorAll('[data-testid="tracklist-row"], [role="row"]')).filter(r => {
		if (!isTrackRow(r)) return false;
		if (cutoff) {
			if (r.contains(cutoff) || cutoff.contains(r)) return false;
			return (r.compareDocumentPosition(cutoff) & 4) !== 0;
		}
		return true;
	});
	return rows.length;
''', null)
int trackCount = trackCountObj instanceof Number ? ((Number) trackCountObj).intValue() : -1
WebUI.verifyEqual(trackCount, 0)
WebUI.takeScreenshot()