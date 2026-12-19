/* Home page: public news browsing with category filter, manual/current local area, search, load more, and live auto-refresh */
(function () {
  'use strict';
  var W2N = window.W2N;
  var grid = document.getElementById('newsGrid');
  var loadMore = document.getElementById('loadMore');
  var empty = document.getElementById('emptyState');
  var chips = document.querySelectorAll('#categoryChips .chip');
  var form = document.getElementById('searchForm');
  var input = document.getElementById('searchInput');

  var localBar = document.getElementById('localAreaBar');
  var homeAreaInput = document.getElementById('homeLocalAreaInput');
  var homeApplyAreaBtn = document.getElementById('homeApplyAreaBtn');
  var homeCurrentLocBtn = document.getElementById('homeCurrentLocBtn');

  var savedArea = W2N.localArea || (function () { try { return localStorage.getItem('w2n_area') || ''; } catch (e) { return ''; } })();
  if (homeAreaInput && savedArea) {
    homeAreaInput.value = savedArea;
  }

  var state = { category: '', q: '', area: savedArea, page: 0, totalPages: 0, renderedIds: {} };
  var SIZE = 9;

  function toggleLocalBar() {
    if (!localBar) return;
    var isLocal = state.category && state.category.toLowerCase() === 'local';
    localBar.classList.toggle('hidden', !isLocal);
    if (isLocal && homeAreaInput && !homeAreaInput.value && state.area) {
      homeAreaInput.value = state.area;
    }
  }

  function load(reset, silent) {
    if (reset) {
      state.page = 0;
      if (!silent) {
        grid.textContent = '';
        state.renderedIds = {};
      }
    }
    var lang = W2N.currentLang || 'English';
    var url = '/api/news?page=' + state.page + '&size=' + SIZE +
      '&category=' + encodeURIComponent(state.category) +
      '&q=' + encodeURIComponent(state.q) +
      '&area=' + encodeURIComponent(state.area || '') +
      '&lang=' + encodeURIComponent(lang) + '&_t=' + Date.now();
    if (!silent) { loadMore.disabled = true; }
    W2N.api('GET', url).then(function (data) {
      if (silent && reset) {
        var fresh = [];
        data.content.forEach(function (a) {
          if (!state.renderedIds[a.id]) {
            state.renderedIds[a.id] = true;
            fresh.push(a);
          }
        });
        for (var i = fresh.length - 1; i >= 0; i--) {
          grid.insertBefore(W2N.renderCard(fresh[i]), grid.firstChild);
        }
      } else {
        data.content.forEach(function (a) {
          if (!state.renderedIds[a.id]) {
            state.renderedIds[a.id] = true;
            grid.appendChild(W2N.renderCard(a));
          }
        });
      }
      state.totalPages = data.totalPages;
      empty.classList.toggle('hidden', grid.children.length > 0);
      if (W2N.applyUiLanguage) { W2N.applyUiLanguage(W2N.currentLang || 'English'); }
      loadMore.classList.toggle('hidden', state.page + 1 >= state.totalPages);
    }).catch(function (e) {
      if (!silent) { W2N.toast(e.message, 'error'); }
    }).then(function () {
      loadMore.disabled = false;
    });
  }

  function applyHomeArea() {
    if (!homeAreaInput) return;
    var val = homeAreaInput.value.trim();
    state.area = val;
    try { localStorage.setItem('w2n_area', val); } catch (e) {}
    load(true, false);
  }

  if (homeApplyAreaBtn) {
    homeApplyAreaBtn.addEventListener('click', applyHomeArea);
  }
  if (homeAreaInput) {
    homeAreaInput.addEventListener('keydown', function (e) {
      if (e.key === 'Enter') {
        e.preventDefault();
        applyHomeArea();
      }
    });
  }
  if (homeCurrentLocBtn && homeAreaInput && W2N.detectCurrentLocation) {
    homeCurrentLocBtn.addEventListener('click', function () {
      W2N.detectCurrentLocation(homeAreaInput, homeCurrentLocBtn, function (place) {
        state.area = place;
        try { localStorage.setItem('w2n_area', place); } catch (e) {}
        load(true, false);
      });
    });
  }

  chips.forEach(function (chip) {
    chip.addEventListener('click', function () {
      chips.forEach(function (c) { c.classList.remove('active'); });
      chip.classList.add('active');
      state.category = chip.getAttribute('data-category') || '';
      toggleLocalBar();
      load(true, false);
    });
  });

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    state.q = input.value.trim();
    load(true, false);
  });

  loadMore.addEventListener('click', function () {
    state.page += 1;
    load(false, false);
  });

  W2N.onLanguageChange = function () { load(true, false); };

  toggleLocalBar();
  load(true, false);

  // Live auto-refresh every 2 seconds
  setInterval(function () {
    if (!document.hidden && state.page === 0) {
      load(true, true);
    }
  }, 2000);
})();
