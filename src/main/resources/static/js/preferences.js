/* Choose the local area, language, and categories that drive the personalized feed */
(function () {
  'use strict';
  var W2N = window.W2N;
  var box = document.getElementById('prefChips');
  var areaInput = document.getElementById('prefLocalArea');
  var langInput = document.getElementById('prefLanguage');
  var saveBtn = document.getElementById('savePrefs');
  var locBtn = document.getElementById('useCurrentLocPref');
  var selected = {};

  if (locBtn && areaInput && W2N.detectCurrentLocation) {
    locBtn.addEventListener('click', function () {
      W2N.detectCurrentLocation(areaInput, locBtn);
    });
  }

  Promise.all([
    W2N.api('GET', '/api/categories'),
    W2N.api('GET', '/api/users/' + encodeURIComponent(W2N.userId))
  ]).then(function (results) {
    var categories = results[0];
    var user = results[1];
    if (areaInput && user.localArea) {
      areaInput.value = user.localArea;
    }
    if (langInput && user.preferredLanguage) {
      langInput.value = user.preferredLanguage;
    }
    (user.preferredCategories || []).forEach(function (c) { selected[c] = true; });
    categories.forEach(function (cat) {
      var label = W2N.translateCategory ? W2N.translateCategory(cat.name) : cat.name;
      var chip = W2N.el('button', 'chip selectable' + (selected[cat.name] ? ' active' : ''), label);
      chip.type = 'button';
      chip.setAttribute('data-category', cat.name);
      chip.setAttribute('data-raw-cat', cat.name);
      chip.title = cat.description || '';
      chip.addEventListener('click', function () {
        selected[cat.name] = !selected[cat.name];
        chip.classList.toggle('active', !!selected[cat.name]);
      });
      box.appendChild(chip);
    });
    if (W2N.applyUiLanguage) { W2N.applyUiLanguage(W2N.currentLang || 'English'); }
  }).catch(function (e) { W2N.toast(e.message, 'error'); });

  saveBtn.addEventListener('click', function () {
    var names = Object.keys(selected).filter(function (k) { return selected[k]; });
    var localArea = areaInput ? areaInput.value.trim() : '';
    if (!localArea) {
      W2N.toast('Please enter your local area or city', 'error');
      return;
    }
    var preferredLanguage = langInput ? langInput.value : 'English';
    saveBtn.disabled = true;
    W2N.api('PUT', '/api/users/' + encodeURIComponent(W2N.userId) + '/preferences', {
      categories: names,
      localArea: localArea,
      preferredLanguage: preferredLanguage
    })
      .then(function () {
        try { localStorage.setItem('w2n_lang', preferredLanguage); } catch (ex) {}
        W2N.toast('Preferences saved', 'success');
        setTimeout(function () { window.location.href = W2N.ctx + '/feed'; }, 700);
      })
      .catch(function (e) { W2N.toast(e.message, 'error'); })
      .then(function () { saveBtn.disabled = false; });
  });
})();
