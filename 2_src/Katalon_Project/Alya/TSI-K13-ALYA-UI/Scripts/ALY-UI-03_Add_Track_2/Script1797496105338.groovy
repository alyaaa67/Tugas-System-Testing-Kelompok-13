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

String markAddButton(String trackKeyword, String query) {
	Object res = WebUI.executeJavaScript('''
        const keyword = (arguments[0] || '').toLowerCase();
        const tokens = (arguments[1] || '').toLowerCase().split(' ').filter(Boolean);
        document.querySelectorAll('[data-katalon-add-target]').forEach(el => el.removeAttribute('data-katalon-add-target'));
        const tracklist = document.querySelector('[data-testid="playlist-tracklist"]');
        const buttons = Array.from(document.querySelectorAll('button')).filter(b => {
            if (b.disabled) return false;
            const r = b.getBoundingClientRect();
            if (r.width === 0 || r.height === 0) return false;
            if (tracklist && tracklist.contains(b)) return false;
            const txt = (b.textContent || '').trim().toLowerCase();
            const aria = (b.getAttribute('aria-label') || '').toLowerCase();
            return txt === 'add' || txt === 'tambah' || aria.startsWith('add to playlist') || aria.includes('tambahkan ke playlist');
        });
        let bestBtn = null;
        let bestScore = -1;
        for (const b of buttons) {
            let row = b.closest('[data-testid="tracklist-row"], [role="row"], [role="listitem"], li');
            if (!row) {
                let p = b.parentElement;
                for (let i = 0; i < 4 && p && p !== document.body; i++) {
                    const pText = (p.textContent || '');
                    if (pText.length < 300 && pText.toLowerCase().includes(keyword)) {
                        row = p;
                        break;
                    }
                    p = p.parentElement;
                }
            }
            if (!row) continue;
            const rowText = (row.textContent || '').toLowerCase();
            if (!keyword || !rowText.includes(keyword)) continue;
            let score = 10;
            for (const tok of tokens) {
                if (rowText.includes(tok)) score += 5;
            }
            const txt = (b.textContent || '').trim().toLowerCase();
            if (txt === 'add' || txt === 'tambah') score += 20;
            if (score > bestScore) {
                bestScore = score;
                bestBtn = b;
            }
        }
        if (!bestBtn) return 'NOT_FOUND';
        bestBtn.scrollIntoView({block: 'center'});
        bestBtn.setAttribute('data-katalon-add-target', 'true');
        return 'FOUND:' + (bestBtn.textContent || '').trim();
    ''', [trackKeyword, query])
	return res != null ? res.toString() : 'NOT_FOUND'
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

void scrollToPlaylistTop() {
	WebUI.executeJavaScript('''
        const tracklist = document.querySelector('[data-testid="playlist-tracklist"]');
        if (tracklist) {
            tracklist.scrollIntoView({block: 'start'});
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

String playlistName = GlobalVariable.playlistName
String playlistResult = WebUI.executeJavaScript('''
	const target = arguments[0];
	const nodes = Array.from(document.querySelectorAll('a, p, span, div')).filter(el => {
		const r = el.getBoundingClientRect();
		if (r.width === 0 || r.height === 0) return false;
		return Array.from(el.childNodes).some(n => n.nodeType === 3 && n.textContent.trim().includes(target));
	});
	if (!nodes.length) return 'NOT_FOUND';
	const el = nodes[0];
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
''', [playlistName])

if (playlistResult && playlistResult.startsWith('http')) {
	WebUI.navigateToUrl(playlistResult)
}
WebUI.delay(3)

if (!WebUI.getUrl().contains('/playlist/')) {
	TestObject playlistRow = byXpath('playlistRow', "//*[@role='listitem' or @role='row' or self::li][contains(normalize-space(.), '${playlistName}')]")
	if (WebUI.waitForElementVisible(playlistRow, 5, FailureHandling.OPTIONAL)) {
		WebUI.click(playlistRow, FailureHandling.OPTIONAL)
		WebUI.delay(3)
	}
}

WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

TestObject searchInput = byXpath('searchInput', "//input[contains(@placeholder, 'Search for songs') or contains(@placeholder, 'songs or episodes') or contains(@placeholder, 'lagu')] | //section[@data-testid='playlist-page']//input[(@role='searchbox' or @type='search' or @type='text' or not(@type)) and not(contains(@placeholder, 'Filter')) and not(contains(@placeholder, 'Search in')) and not(contains(@placeholder, 'What do you want'))]")

if (!WebUI.waitForElementVisible(searchInput, 5, FailureHandling.OPTIONAL)) {
	WebUI.executeJavaScript('''
		const btns = Array.from(document.querySelectorAll('button'));
		const findMore = btns.find(b => {
			const t = (b.textContent || '').trim().toLowerCase();
			return t.includes('find more') || t.includes('cari lainnya');
		});
		if (findMore) {
			findMore.scrollIntoView({block: 'center'});
			findMore.click();
		}
	''', null)
	WebUI.delay(2)
}

WebUI.waitForElementVisible(searchInput, 15)
WebUI.scrollToElement(searchInput, 5, FailureHandling.OPTIONAL)
WebUI.enhancedClick(searchInput)
WebUI.clearText(searchInput)
WebUI.setText(searchInput, GlobalVariable.track2Query)
WebUI.delay(3)

String markStatus = 'NOT_FOUND'
for (int i = 0; i < 10; i++) {
	markStatus = markAddButton(GlobalVariable.expectedTrack2, GlobalVariable.track2Query)
	if (markStatus.startsWith('FOUND:')) {
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(markStatus.startsWith('FOUND:'), true)
WebUI.delay(1)

TestObject exactBtnAdd = byXpath('exactBtnAdd', "//button[@data-katalon-add-target='true']")
WebUI.click(exactBtnAdd, FailureHandling.OPTIONAL)

Map state = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 5; i++) {
	WebUI.delay(1)
	state = getPlaylistState(playlistName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
	if (state.count == 2 && state.hasTrack1 && state.hasTrack2) {
		break
	}
}

if (!(state.count == 2 && state.hasTrack1 && state.hasTrack2)) {
	WebUI.executeJavaScript('''
		const btn = document.querySelector('button[data-katalon-add-target="true"]');
		if (btn) {
			btn.scrollIntoView({block: 'center'});
			btn.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
			btn.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
			btn.click();
		}
	''', null)
	for (int i = 0; i < 5; i++) {
		WebUI.delay(1)
		state = getPlaylistState(playlistName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
		if (state.count == 2 && state.hasTrack1 && state.hasTrack2) {
			break
		}
	}
}

WebUI.verifyEqual(state.count, 2)
WebUI.verifyEqual(state.hasTrack1, true)
WebUI.verifyEqual(state.hasTrack2, true)
scrollToPlaylistTop()
WebUI.takeScreenshot()

WebUI.refresh()
WebUI.waitForElementVisible(userProfile, 30)
WebUI.delay(3)
WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

Map afterState = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 8; i++) {
	afterState = getPlaylistState(playlistName, GlobalVariable.expectedTrack1, GlobalVariable.expectedTrack2)
	if (afterState.count == 2 && afterState.hasTrack1 && afterState.hasTrack2) {
		break
	}
	WebUI.delay(1)
}

WebUI.verifyEqual(afterState.count, 2)
WebUI.verifyEqual(afterState.hasTrack1, true)
WebUI.verifyEqual(afterState.hasTrack2, true)
scrollToPlaylistTop()
WebUI.takeScreenshot()