/* Personalized feed page with real-time live updates */
(function () {
  'use strict';
  var W2N = window.W2N;
  var grid = document.getElementById('feedGrid');
  var empty = document.getElementById('emptyState');
  var info = document.getElementById('feedInfo');
  var refreshBtn = document.getElementById('refreshFeedBtn');
  var renderedIds = {};

  function loadFeed(notify, silent) {
    if (refreshBtn && !silent) { refreshBtn.disabled = true; }
    if (!silent) { info.textContent = W2N.t ? W2N.t('loadingStories') : 'Fetching latest stories...'; }
    var lang = W2N.currentLang || 'English';
    W2N.api('GET', '/api/news/feed/' + encodeURIComponent(W2N.userId) + '?limit=30&lang=' + encodeURIComponent(lang) + '&_t=' + Date.now()).then(function (items) {
      if (silent) {
        var fresh = [];
        items.forEach(function (a) {
          if (!renderedIds[a.id]) {
            renderedIds[a.id] = true;
            fresh.push(a);
          }
        });
        for (var i = fresh.length - 1; i >= 0; i--) {
          grid.insertBefore(W2N.renderCard(fresh[i]), grid.firstChild);
        }
      } else {
        grid.textContent = '';
        renderedIds = {};
        items.forEach(function (a) {
          renderedIds[a.id] = true;
          grid.appendChild(W2N.renderCard(a));
        });
      }
      empty.classList.toggle('hidden', grid.children.length > 0);
      if (W2N.applyUiLanguage) { W2N.applyUiLanguage(W2N.currentLang || 'English'); }
      var langLabel = W2N.currentLang ? ' · ' + W2N.currentLang : '';
      var suffix = W2N.t ? W2N.t('storiesSuffix') : 'latest stories';
      var locLbl = W2N.t ? W2N.t('localPrefix') : 'Local:';
      info.textContent = grid.children.length + ' ' + suffix + (W2N.localArea ? ' (' + locLbl + ' ' + W2N.localArea + ')' : '') + langLabel;
      if (notify) { W2N.toast('News updated', 'success'); }
    }).catch(function (e) {
      if (!silent) { W2N.toast(e.message, 'error'); }
    }).then(function () {
      if (refreshBtn) { refreshBtn.disabled = false; }
    });
  }

  if (refreshBtn) {
    refreshBtn.addEventListener('click', function () { loadFeed(true, false); });
  }

  W2N.onLanguageChange = function () { loadFeed(false, false); };

  loadFeed(false, false);

  // Live auto-refresh every 2 seconds
  setInterval(function () {
    if (!document.hidden) {
      loadFeed(false, true);
    }
  }, 2000);
})();
