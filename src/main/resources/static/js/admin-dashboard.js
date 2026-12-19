/* Admin dashboard: counters, bar charts and most read stories */
(function () {
  'use strict';
  var W2N = window.W2N;

  function stat(id, value) { document.getElementById(id).textContent = value; }

  function bars(containerId, data) {
    var box = document.getElementById(containerId);
    box.textContent = '';
    var names = Object.keys(data);
    var max = 1;
    names.forEach(function (n) { max = Math.max(max, data[n]); });
    names.forEach(function (n) {
      var row = W2N.el('div', 'bar-row cat-' + W2N.slug(n));
      row.appendChild(W2N.el('span', null, n));
      var track = W2N.el('div', 'bar-track');
      var fill = W2N.el('div', 'bar-fill');
      fill.style.width = Math.round((data[n] / max) * 100) + '%';
      track.appendChild(fill);
      row.appendChild(track);
      row.appendChild(W2N.el('strong', null, String(data[n])));
      box.appendChild(row);
    });
  }

  function loadAnalytics() {
    return W2N.api('GET', '/api/admin/analytics').then(function (d) {
      stat('statUsers', d.totalUsers);
      stat('statArticles', d.totalArticles);
      stat('statCategories', d.totalCategories);
      stat('statReads', d.totalReads);
      bars('articlesChart', d.articlesByCategory);
      bars('readsChart', d.readsByCategory);
      var list = document.getElementById('topList');
      list.textContent = '';
      if (!d.topArticles.length) {
        list.appendChild(W2N.el('li', null, 'No reading activity yet.'));
      }
      d.topArticles.forEach(function (a) {
        var li = document.createElement('li');
        var link = W2N.el('a', null, a.title);
        link.href = W2N.ctx + '/article/' + a.id;
        li.appendChild(link);
        li.appendChild(W2N.el('span', 'tag cat-' + W2N.slug(a.category), ' ' + a.category + ' · ' + a.reads + ' reads'));
        list.appendChild(li);
      });
      if (W2N.applyUiLanguage) { W2N.applyUiLanguage(W2N.currentLang || 'English'); }
    }).catch(function (e) { W2N.toast(e.message, 'error'); });
  }

  loadAnalytics();
  setInterval(function () { if (!document.hidden) { loadAnalytics(); } }, 2000);
})();
