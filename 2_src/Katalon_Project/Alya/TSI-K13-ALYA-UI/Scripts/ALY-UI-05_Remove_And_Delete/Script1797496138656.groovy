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

String extractPlaylistId(String url) {
	if (!url || !url.contains('/playlist/')) {
		return ''
	}
	String after = url.substring(url.indexOf('/playlist/') + '/playlist/'.length())
	int qIdx = after.indexOf('?')
	if (qIdx >= 0) {
		after = after.substring(0, qIdx)
	}
	int sIdx = after.indexOf('/')
	if (sIdx >= 0) {
		after = after.substring(0, sIdx)
	}
	return after.trim()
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

boolean hasPlaylistInLibrary(String targetName, String playlistId) {
	Object res = WebUI.executeJavaScript('''
        const target = (arguments[0] || '').toLowerCase().trim();
        const pid = (arguments[1] || '').trim();
        const isIgnored = (el) => Boolean(el.closest('main, section[data-testid="playlist-page"], [role="alert"], [role="status"], [role="dialog"], [role="alertdialog"], #onetrust-banner-sdk, [data-testid="toast"]'));
        const isVisible = (el) => {
            const st = window.getComputedStyle(el);
            if (st.display === 'none' || st.visibility === 'hidden' || st.opacity === '0') return false;
            const r = el.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        };
        const sidebar = document.querySelector('#Desktop_LeftSidebar_Id, aside, [aria-label*="Your Library"], [aria-label*="Koleksi"]');
        const scope = sidebar || document;
        if (pid) {
            const links = Array.from(scope.querySelectorAll('a[href*="/playlist/' + pid + '"]'));
            if (links.some(el => !isIgnored(el) && isVisible(el))) {
                return true;
            }
        }
        if (!target) return false;
        const items = Array.from(scope.querySelectorAll('a, p, span, div, li, [role="listitem"], [data-testid="rootlist-item"]'));
        return items.some(el => {
            if (isIgnored(el) || !isVisible(el)) return false;
            const ownText = Array.from(el.childNodes).filter(n => n.nodeType === 3).map(n => n.textContent.trim().toLowerCase()).join(' ').trim();
            if (ownText && (ownText === target || (ownText.includes(target) && !ownText.includes('deleted') && !ownText.includes('dihapus') && !ownText.includes('undo') && !ownText.includes('urungkan')))) {
                return true;
            }
            const aria = (el.getAttribute('aria-label') || '').trim().toLowerCase();
            if (aria && aria.includes(target) && !aria.includes('deleted') && !aria.includes('dihapus') && !aria.includes('undo') && !aria.includes('urungkan')) {
                return true;
            }
            return false;
        });
    ''', [targetName, playlistId])
	return Boolean.TRUE.equals(res)
}

boolean isSidebarReady() {
	Object res = WebUI.executeJavaScript('''
        const sidebar = document.querySelector('#Desktop_LeftSidebar_Id, aside, [aria-label*="Your Library"], [aria-label*="Koleksi"]');
        if (!sidebar) return false;
        const r = sidebar.getBoundingClientRect();
        if (r.width === 0 || r.height === 0) return false;
        const hasControls = sidebar.querySelector('button[aria-label*="Create"], button[aria-label*="Buat"], a[href*="/collection/"], a[href*="/playlist/"], [data-testid="rootlist-item"], [role="listitem"]');
        if (hasControls) return true;
        const text = (sidebar.textContent || '').toLowerCase();
        return text.includes('your library') || text.includes('koleksi kamu') || text.includes('create your first playlist') || text.includes('buat playlist pertamamu');
    ''', null)
	return Boolean.TRUE.equals(res)
}

boolean isContextMenuOpen() {
	Object res = WebUI.executeJavaScript('''
        const menus = Array.from(document.querySelectorAll('#context-menu, [data-testid="context-menu"], [role="menu"], [data-tippy-root]'));
        return menus.some(m => {
            const r = m.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        });
    ''', null)
	return Boolean.TRUE.equals(res)
}

boolean isConfirmDialogOpen() {
	Object res = WebUI.executeJavaScript('''
        const dialogs = Array.from(document.querySelectorAll('[role="dialog"], [role="alertdialog"], [aria-modal="true"], [data-testid="confirm-dialog"], .GenericModal')).filter(d => {
            const r = d.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        });
        return dialogs.length > 0;
    ''', null)
	return Boolean.TRUE.equals(res)
}

String markDeleteMenuItem() {
	Object res = WebUI.executeJavaScript('''
        document.querySelectorAll('[data-katalon-delete-item]').forEach(el => el.removeAttribute('data-katalon-delete-item'));
        const menus = Array.from(document.querySelectorAll('#context-menu, [data-testid="context-menu"], [role="menu"], [data-tippy-root]')).filter(m => {
            const r = m.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        });
        const matchFn = (el) => {
            const r = el.getBoundingClientRect();
            if (r.width === 0 || r.height === 0) return false;
            const t = (el.textContent || '').trim().toLowerCase();
            return t === 'delete' || t === 'hapus' || t === 'delete playlist' || t === 'hapus playlist' || ((t.includes('delete') || t.includes('hapus')) && !t.includes('folder') && !t.includes('remove') && !t.includes('account') && !t.includes('akun'));
        };
        for (const m of menus) {
            const primary = Array.from(m.querySelectorAll('button, [role="menuitem"], a'));
            const fallback = Array.from(m.querySelectorAll('li'));
            const target = primary.find(matchFn) || fallback.find(matchFn);
            if (target) {
                target.scrollIntoView({block: 'center'});
                target.setAttribute('data-katalon-delete-item', 'true');
                return 'FOUND';
            }
        }
        return 'NOT_FOUND';
    ''', null)
	return res != null ? res.toString() : 'NOT_FOUND'
}

String markConfirmDeleteButton() {
	Object res = WebUI.executeJavaScript('''
        document.querySelectorAll('[data-katalon-confirm-delete]').forEach(el => el.removeAttribute('data-katalon-confirm-delete'));
        const byId = document.querySelector('button[data-testid="confirm-dialog-confirm-button"]');
        if (byId) {
            const r = byId.getBoundingClientRect();
            if (r.width > 0 && r.height > 0) {
                byId.setAttribute('data-katalon-confirm-delete', 'true');
                return 'FOUND';
            }
        }
        const dialogs = Array.from(document.querySelectorAll('[role="dialog"], [role="alertdialog"], [aria-modal="true"], [data-testid="confirm-dialog"], .GenericModal')).filter(d => {
            const r = d.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        });
        for (const d of dialogs) {
            const btn = Array.from(d.querySelectorAll('button')).find(b => {
                const r = b.getBoundingClientRect();
                if (r.width === 0 || r.height === 0) return false;
                const t = (b.textContent || '').trim().toLowerCase();
                return t === 'delete' || t === 'hapus' || t === 'delete playlist' || t === 'hapus playlist';
            });
            if (btn) {
                btn.setAttribute('data-katalon-confirm-delete', 'true');
                return 'FOUND';
            }
        }
        const globalBtns = Array.from(document.querySelectorAll('button')).filter(b => {
            if (b.closest('main, section[data-testid="playlist-page"], #Desktop_LeftSidebar_Id, aside, #context-menu, [data-testid="context-menu"], [role="menu"], [data-tippy-root]')) return false;
            const r = b.getBoundingClientRect();
            if (r.width === 0 || r.height === 0) return false;
            const t = (b.textContent || '').trim().toLowerCase();
            return t === 'delete' || t === 'hapus';
        });
        if (globalBtns.length > 0) {
            const target = globalBtns[globalBtns.length - 1];
            target.setAttribute('data-katalon-confirm-delete', 'true');
            return 'FOUND';
        }
        return 'NOT_FOUND';
    ''', null)
	return res != null ? res.toString() : 'NOT_FOUND'
}

String markPlaylistMoreButton(String playlistName) {
	Object res = WebUI.executeJavaScript('''
        const pName = (arguments[0] || '').toLowerCase();
        document.querySelectorAll('[data-katalon-playlist-more]').forEach(el => el.removeAttribute('data-katalon-playlist-more'));
        const page = document.querySelector('section[data-testid="playlist-page"]') || document.querySelector('main');
        if (!page) return 'NOT_FOUND';
        const candidates = Array.from(page.querySelectorAll('button[data-testid="more-button"], button[aria-label*="More options"], button[aria-label*="Opsi lainnya"]')).filter(b => {
            if (b.closest('[data-testid="playlist-tracklist"], [data-testid="tracklist-row"], [role="row"]')) return false;
            const r = b.getBoundingClientRect();
            return r.width > 0 && r.height > 0;
        });
        let target = candidates.find(b => Boolean(b.closest('[data-testid="action-bar-row"]')) && !b.closest('[data-testid="topbar"]'));
        if (!target) {
            target = candidates.find(b => {
                const aria = (b.getAttribute('aria-label') || '').toLowerCase();
                return pName && aria.includes(pName) && !b.closest('[data-testid="topbar"]');
            });
        }
        if (!target && candidates.length > 0) {
            target = candidates.find(b => !b.closest('[data-testid="topbar"]')) || candidates[0];
        }
        if (!target) return 'NOT_FOUND';
        target.scrollIntoView({block: 'center'});
        target.setAttribute('data-katalon-playlist-more', 'true');
        return 'FOUND';
    ''', [playlistName])
	return res != null ? res.toString() : 'NOT_FOUND'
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

String markTargetTrackRow(String trackKeyword, String playlistName) {
	Object res = WebUI.executeJavaScript('''
        const keyword = (arguments[0] || '').toLowerCase();
        const pName = (arguments[1] || '').toLowerCase();
        document.querySelectorAll('[data-katalon-target-row]').forEach(el => el.removeAttribute('data-katalon-target-row'));
        document.querySelectorAll('[data-katalon-track-more]').forEach(el => el.removeAttribute('data-katalon-track-more'));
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
        let rows = [];
        const tracklist = document.querySelector('[data-testid="playlist-tracklist"]');
        if (tracklist) {
            rows = rowsFrom(tracklist);
        } else {
            const grids = Array.from(document.querySelectorAll('[role="grid"]'));
            const matchedGrid = grids.find(g => pName && (g.getAttribute('aria-label') || '').toLowerCase().includes(pName));
            if (matchedGrid) {
                rows = rowsFrom(matchedGrid);
            } else {
                const page = document.querySelector('section[data-testid="playlist-page"]') || document.querySelector('main');
                if (page) rows = rowsFrom(page);
            }
        }
        const targetRow = rows.find(r => (r.textContent || '').toLowerCase().includes(keyword));
        if (!targetRow) return 'NOT_FOUND';
        targetRow.scrollIntoView({block: 'center'});
        targetRow.setAttribute('data-katalon-target-row', 'true');
        const moreBtn = Array.from(targetRow.querySelectorAll('button')).find(b => {
            const tid = (b.getAttribute('data-testid') || '').toLowerCase();
            const aria = (b.getAttribute('aria-label') || '').toLowerCase();
            return tid === 'more-button' || aria.startsWith('more options') || aria.startsWith('opsi lainnya') || aria.includes('more options for') || aria.includes('opsi lainnya untuk');
        });
        if (moreBtn) {
            moreBtn.setAttribute('data-katalon-track-more', 'true');
            return 'FOUND_WITH_BTN';
        }
        return 'FOUND_NO_BTN';
    ''', [trackKeyword, playlistName])
	return res != null ? res.toString() : 'NOT_FOUND'
}

WebUI.openBrowser('')
WebUI.maximizeWindow()
WebUI.navigateToUrl('https://open.spotify.com/')

TestObject userProfile = byXpath('userProfile', "//button[@data-testid='user-widget-link'] | //*[@data-testid='user-widget-avatar']")
WebUI.waitForElementVisible(userProfile, 120)
WebUI.delay(2)

String playlistName = GlobalVariable.playlistNameRev
String trackToKeep = GlobalVariable.expectedTrack1
String trackToRemove = GlobalVariable.expectedTrack2

String playlistResult = 'NOT_FOUND'
for (int i = 0; i < 8; i++) {
	Object res = WebUI.executeJavaScript('''
		const target = arguments[0];
		const nodes = Array.from(document.querySelectorAll('a, p, span, div')).filter(el => {
			const r = el.getBoundingClientRect();
			if (r.width === 0 || r.height === 0) return false;
			return Array.from(el.childNodes).some(n => n.nodeType === 3 && n.textContent.trim().includes(target));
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
	''', [playlistName])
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
	TestObject playlistRow = byXpath('playlistRow', "//*[@role='listitem' or @role='row' or self::li][contains(normalize-space(.), '${playlistName}')]")
	if (WebUI.waitForElementVisible(playlistRow, 5, FailureHandling.OPTIONAL)) {
		WebUI.click(playlistRow, FailureHandling.OPTIONAL)
		WebUI.delay(3)
	}
}

WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)
String playlistId = extractPlaylistId(WebUI.getUrl())

Map initialState = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 8; i++) {
	initialState = getPlaylistState(playlistName, trackToKeep, trackToRemove)
	if (initialState.count == 2 && initialState.hasTrack1 && initialState.hasTrack2) {
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(initialState.count, 2)
WebUI.verifyEqual(initialState.hasTrack1, true)
WebUI.verifyEqual(initialState.hasTrack2, true)

boolean removedTrack = false
for (int attempt = 0; attempt < 3; attempt++) {
	String markRes = markTargetTrackRow(trackToRemove, playlistName)
	if (markRes == 'NOT_FOUND') {
		WebUI.delay(1)
		continue
	}
	TestObject targetRowObj = byXpath('targetRowObj', "//*[@data-katalon-target-row='true']")
	WebUI.mouseOver(targetRowObj, FailureHandling.OPTIONAL)
	WebUI.delay(1)
	markRes = markTargetTrackRow(trackToRemove, playlistName)
	if (markRes == 'FOUND_WITH_BTN') {
		TestObject trackMoreObj = byXpath('trackMoreObj', "//button[@data-katalon-track-more='true']")
		WebUI.click(trackMoreObj, FailureHandling.OPTIONAL)
		WebUI.delay(1)
		if (!isContextMenuOpen()) {
			WebUI.executeJavaScript('''
				const btn = document.querySelector('button[data-katalon-track-more="true"]');
				if (btn) {
					btn.scrollIntoView({block: 'center'});
					btn.click();
				}
			''', null)
			WebUI.delay(1)
		}
	}
	if (!isContextMenuOpen()) {
		WebUI.rightClick(targetRowObj, FailureHandling.OPTIONAL)
		WebUI.delay(1)
	}
	if (!isContextMenuOpen()) {
		WebUI.executeJavaScript('''
			const row = document.querySelector('[data-katalon-target-row="true"]');
			if (row) {
				const r = row.getBoundingClientRect();
				row.dispatchEvent(new MouseEvent('contextmenu', {
					bubbles: true,
					cancelable: true,
					view: window,
					button: 2,
					clientX: r.left + r.width / 2,
					clientY: r.top + r.height / 2
				}));
			}
		''', null)
		WebUI.delay(1)
	}
	if (isContextMenuOpen()) {
		Object removeMark = WebUI.executeJavaScript('''
			document.querySelectorAll('[data-katalon-remove-track]').forEach(el => el.removeAttribute('data-katalon-remove-track'));
			const menus = Array.from(document.querySelectorAll('#context-menu, [data-testid="context-menu"], [role="menu"], [data-tippy-root]')).filter(m => {
				const r = m.getBoundingClientRect();
				return r.width > 0 && r.height > 0;
			});
			for (const m of menus) {
				const items = Array.from(m.querySelectorAll('button, [role="menuitem"]'));
				const target = items.find(el => {
					const t = (el.textContent || '').trim().toLowerCase();
					return t.includes('remove from this playlist') || t.includes('hapus dari playlist ini') || t.includes('hapus dari playlist');
				});
				if (target) {
					target.setAttribute('data-katalon-remove-track', 'true');
					return 'FOUND';
				}
			}
			return 'NOT_FOUND';
		''', null)
		if (removeMark != null && removeMark.toString() == 'FOUND') {
			TestObject removeObj = byXpath('removeObj', "//*[@data-katalon-remove-track='true']")
			WebUI.click(removeObj, FailureHandling.OPTIONAL)
			WebUI.delay(1)
			if (isContextMenuOpen()) {
				WebUI.executeJavaScript('''
					const el = document.querySelector('[data-katalon-remove-track="true"]');
					if (el) {
						el.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
						el.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
						el.click();
					}
				''', null)
			}
			for (int w = 0; w < 6; w++) {
				WebUI.delay(1)
				Map st = getPlaylistState(playlistName, trackToKeep, trackToRemove)
				if (st.count == 1 && st.hasTrack1 && !st.hasTrack2) {
					removedTrack = true
					break
				}
			}
		}
	}
	if (removedTrack) {
		break
	}
}

WebUI.verifyEqual(removedTrack, true)

WebUI.refresh()
WebUI.waitForElementVisible(userProfile, 30)
WebUI.delay(3)
WebUI.verifyMatch(WebUI.getUrl(), '.*spotify\\.com/playlist/.*', true)

Map afterRemoveState = [count: -1, hasTrack1: false, hasTrack2: false]
for (int i = 0; i < 8; i++) {
	afterRemoveState = getPlaylistState(playlistName, trackToKeep, trackToRemove)
	if (afterRemoveState.count == 1 && afterRemoveState.hasTrack1 && !afterRemoveState.hasTrack2) {
		break
	}
	WebUI.delay(1)
}
WebUI.verifyEqual(afterRemoveState.count, 1)
WebUI.verifyEqual(afterRemoveState.hasTrack1, true)
WebUI.verifyEqual(afterRemoveState.hasTrack2, false)
scrollToHeader()
WebUI.takeScreenshot()

boolean deleteConfirmed = false
for (int attempt = 0; attempt < 2; attempt++) {
	if (!hasPlaylistInLibrary(playlistName, playlistId)) {
		deleteConfirmed = true
		break
	}
	String deleteItemReady = 'NOT_FOUND'
	String moreMarked = markPlaylistMoreButton(playlistName)
	if (moreMarked == 'FOUND') {
		WebUI.delay(1)
		TestObject playlistMoreObj = byXpath('playlistMoreObj', "//button[@data-katalon-playlist-more='true']")
		WebUI.click(playlistMoreObj, FailureHandling.OPTIONAL)
		for (int w = 0; w < 3; w++) {
			WebUI.delay(1)
			deleteItemReady = markDeleteMenuItem()
			if (deleteItemReady == 'FOUND') {
				break
			}
		}
		if (deleteItemReady != 'FOUND' && !isContextMenuOpen()) {
			WebUI.executeJavaScript('''
				const b = document.querySelector('button[data-katalon-playlist-more="true"]');
				if (b) {
					b.scrollIntoView({block: 'center'});
					b.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
					b.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
					b.click();
				}
			''', null)
			for (int w = 0; w < 3; w++) {
				WebUI.delay(1)
				deleteItemReady = markDeleteMenuItem()
				if (deleteItemReady == 'FOUND') {
					break
				}
			}
		}
	}
	if (deleteItemReady != 'FOUND') {
		Object sbMarked = WebUI.executeJavaScript('''
			const target = arguments[0];
			document.querySelectorAll('[data-katalon-sidebar-playlist]').forEach(el => el.removeAttribute('data-katalon-sidebar-playlist'));
			const nodes = Array.from(document.querySelectorAll('#Desktop_LeftSidebar_Id a, #Desktop_LeftSidebar_Id p, #Desktop_LeftSidebar_Id span, [role="listitem"] a, [role="listitem"] p, [role="listitem"] span')).filter(el => {
				if (el.closest('main, section[data-testid="playlist-page"]')) return false;
				const r = el.getBoundingClientRect();
				if (r.width === 0 || r.height === 0) return false;
				return Array.from(el.childNodes).some(n => n.nodeType === 3 && n.textContent.trim().includes(target));
			});
			if (!nodes.length) return 'NOT_FOUND';
			const el = nodes.find(n => (n.textContent || '').trim() === target) || nodes[0];
			el.scrollIntoView({block: 'center'});
			el.setAttribute('data-katalon-sidebar-playlist', 'true');
			return 'FOUND';
		''', [playlistName])
		if (sbMarked != null && sbMarked.toString() == 'FOUND') {
			TestObject sbPlaylistObj = byXpath('sbPlaylistObj', "//*[@data-katalon-sidebar-playlist='true']")
			WebUI.rightClick(sbPlaylistObj, FailureHandling.OPTIONAL)
			for (int w = 0; w < 3; w++) {
				WebUI.delay(1)
				deleteItemReady = markDeleteMenuItem()
				if (deleteItemReady == 'FOUND') {
					break
				}
			}
			if (deleteItemReady != 'FOUND') {
				WebUI.executeJavaScript('''
					const el = document.querySelector('[data-katalon-sidebar-playlist="true"]');
					if (el) {
						const r = el.getBoundingClientRect();
						el.dispatchEvent(new MouseEvent('contextmenu', {
							bubbles: true,
							cancelable: true,
							view: window,
							button: 2,
							clientX: r.left + r.width / 2,
							clientY: r.top + r.height / 2
						}));
					}
				''', null)
				for (int w = 0; w < 3; w++) {
					WebUI.delay(1)
					deleteItemReady = markDeleteMenuItem()
					if (deleteItemReady == 'FOUND') {
						break
					}
				}
			}
		}
	}
	if (deleteItemReady == 'FOUND') {
		TestObject deleteItemObj = byXpath('deleteItemObj', "//*[@data-katalon-delete-item='true']")
		WebUI.click(deleteItemObj, FailureHandling.OPTIONAL)
		String confirmMark = 'NOT_FOUND'
		for (int c = 0; c < 4; c++) {
			WebUI.delay(1)
			confirmMark = markConfirmDeleteButton()
			if (confirmMark == 'FOUND') {
				break
			}
		}
		if (confirmMark != 'FOUND' && isContextMenuOpen()) {
			WebUI.executeJavaScript('''
				const el = document.querySelector('[data-katalon-delete-item="true"]');
				if (el) {
					el.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
					el.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
					el.click();
				}
			''', null)
			for (int c = 0; c < 4; c++) {
				WebUI.delay(1)
				confirmMark = markConfirmDeleteButton()
				if (confirmMark == 'FOUND') {
					break
				}
			}
		}
		if (confirmMark == 'FOUND') {
			TestObject confirmObj = byXpath('confirmObj', "//button[@data-katalon-confirm-delete='true']")
			WebUI.click(confirmObj, FailureHandling.OPTIONAL)
			WebUI.delay(1)
			if (isConfirmDialogOpen()) {
				WebUI.executeJavaScript('''
					const b = document.querySelector('button[data-katalon-confirm-delete="true"]');
					if (b) {
						b.dispatchEvent(new MouseEvent('mousedown', {bubbles: true, cancelable: true, view: window}));
						b.dispatchEvent(new MouseEvent('mouseup', {bubbles: true, cancelable: true, view: window}));
						b.click();
					}
				''', null)
			}
			for (int w = 0; w < 8; w++) {
				WebUI.delay(1)
				boolean dialogClosed = !isConfirmDialogOpen()
				boolean leftUrl = !playlistId || !WebUI.getUrl().contains('/playlist/' + playlistId)
				boolean goneFromLib = !hasPlaylistInLibrary(playlistName, playlistId)
				if (dialogClosed && (leftUrl || goneFromLib)) {
					deleteConfirmed = true
					break
				}
			}
			if (deleteConfirmed) {
				break
			}
		}
	}
}

if (!deleteConfirmed) {
	Object diag = WebUI.executeJavaScript('''
		return JSON.stringify({
			url: location.href,
			playlistId: arguments[0],
			dialogOpen: Array.from(document.querySelectorAll('[role="dialog"], [role="alertdialog"], [aria-modal="true"], [data-testid="confirm-dialog"]')).length
		});
	''', [playlistId])
	WebUI.comment('DELETE_DIAG: ' + String.valueOf(diag))
}

WebUI.refresh()
WebUI.waitForElementVisible(userProfile, 30)
WebUI.delay(3)

boolean sidebarReady = false
for (int i = 0; i < 15; i++) {
	if (isSidebarReady()) {
		sidebarReady = true
		break
	}
	WebUI.delay(1)
}
WebUI.delay(2)
WebUI.verifyEqual(sidebarReady, true)

if (playlistId && WebUI.getUrl().contains('/playlist/' + playlistId)) {
	WebUI.navigateToUrl('https://open.spotify.com/')
	WebUI.waitForElementVisible(userProfile, 30)
	WebUI.delay(3)
	for (int i = 0; i < 10; i++) {
		if (isSidebarReady()) {
			break
		}
		WebUI.delay(1)
	}
	WebUI.delay(2)
}

boolean stillInLibrary = hasPlaylistInLibrary(playlistName, playlistId)
WebUI.verifyEqual(stillInLibrary, false)
WebUI.takeScreenshot()