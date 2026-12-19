/* Bookmarks / Save for Later page */
(function () {
  'use strict';
  var W2N = window.W2N;
  var grid = document.getElementById('savedGrid');
  var empty = document.getElementById('emptyState');
  var info = document.getElementById('savedInfo');

  function loadSaved() {
    W2N.api('GET', '/api/bookmarks/' + encodeURIComponent(W2N.userId) + '?_t=' + Date.now()).then(function (items) {
      grid.textContent = '';
      items.forEach(function (a) {
        W2N.bookmarkedIds[a.id] = true;
        grid.appendChild(W2N.renderCard(a));
      });
      empty.classList.toggle('hidden', items.length > 0);
      info.textContent = items.length + (items.length === 1 ? ' saved story' : ' saved stories');
    }).catch(function (e) {
      W2N.toast(e.message, 'error');
    });
  }

  W2N.onBookmarkChange = function (articleId, saved) {
    if (!saved && window.location.pathname.indexOf('/bookmarks') !== -1) {
      loadSaved();
    }
  };

  loadSaved();
})();
