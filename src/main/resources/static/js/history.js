/* Reading history table */
(function () {
  'use strict';
  var W2N = window.W2N;
  var body = document.getElementById('historyBody');
  var empty = document.getElementById('emptyState');
  var wrap = document.getElementById('historyWrap');

  W2N.api('GET', '/api/history/' + encodeURIComponent(W2N.userId)).then(function (items) {
    items.forEach(function (h) {
      var tr = document.createElement('tr');
      var tdTitle = document.createElement('td');
      var link = W2N.el('a', null, h.title);
      link.href = W2N.ctx + '/article/' + h.articleId;
      tdTitle.appendChild(link);
      var tdCat = document.createElement('td');
      var tag = W2N.el('span', 'tag cat-' + W2N.slug(h.category), h.category || '');
      tdCat.appendChild(tag);
      tr.appendChild(tdTitle);
      tr.appendChild(tdCat);
      tr.appendChild(W2N.el('td', null, W2N.formatDate(h.readAt)));
      body.appendChild(tr);
    });
    wrap.classList.toggle('hidden', items.length === 0);
    empty.classList.toggle('hidden', items.length > 0);
  }).catch(function (e) { W2N.toast(e.message, 'error'); });
})();
