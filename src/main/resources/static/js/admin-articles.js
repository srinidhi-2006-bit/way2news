/* Admin: list, search, add, edit, delete news articles */
(function () {
  'use strict';
  var W2N = window.W2N;
  var body = document.getElementById('articlesBody');
  var searchInput = document.getElementById('adminSearch');
  var categorySelect = document.getElementById('adminCategory');
  var pageInfo = document.getElementById('pageInfo');
  var prev = document.getElementById('prevPage');
  var next = document.getElementById('nextPage');
  var newBtn = document.getElementById('newArticle');

  var formModal = document.getElementById('formModal');
  var form = document.getElementById('articleForm');
  var formTitle = document.getElementById('formHeading');
  var formError = document.getElementById('formError');
  var summaryField = document.getElementById('fSummary');
  var counter = document.getElementById('summaryCount');
  var contentField = document.getElementById('fContent');
  var contentCounter = document.getElementById('contentCount');

  var state = { page: 0, totalPages: 0, q: '', category: '', editingId: null };

  function load() {
    var url = '/api/admin/news?page=' + state.page + '&size=8&category=' + encodeURIComponent(state.category) +
      '&q=' + encodeURIComponent(state.q);
    W2N.api('GET', url).then(function (data) {
      state.totalPages = data.totalPages;
      body.textContent = '';
      data.content.forEach(addRow);
      if (!data.content.length) {
        var tr = document.createElement('tr');
        var td = W2N.el('td', null, 'No articles found.');
        td.colSpan = 4;
        tr.appendChild(td);
        body.appendChild(tr);
      }
      pageInfo.textContent = 'Page ' + (data.totalPages === 0 ? 0 : state.page + 1) + ' of ' + data.totalPages +
        ' \u00b7 ' + data.totalElements + ' articles';
      prev.disabled = state.page <= 0;
      next.disabled = state.page + 1 >= data.totalPages;
    }).catch(function (e) { W2N.toast(e.message, 'error'); });
  }

  function addRow(a) {
    var tr = document.createElement('tr');

    var tdTitle = document.createElement('td');
    var link = W2N.el('a', null, a.title);
    link.href = W2N.ctx + '/article/' + a.id;
    tdTitle.appendChild(link);
    tdTitle.appendChild(W2N.el('div', 'article-meta', (a.source || '') + ' \u00b7 ' + W2N.formatDate(a.publishedAt)));
    tr.appendChild(tdTitle);

    var tdCat = document.createElement('td');
    tdCat.appendChild(W2N.el('span', 'tag cat-' + W2N.slug(a.category), a.category));
    tr.appendChild(tdCat);

    tr.appendChild(W2N.el('td', null, a.summary.length > 90 ? a.summary.substring(0, 90) + '\u2026' : a.summary));

    var tdActions = document.createElement('td');
    var edit = W2N.el('button', 'btn btn-outline btn-sm', 'Edit');
    edit.type = 'button';
    edit.addEventListener('click', function () { openForm(a); });
    var del = W2N.el('button', 'btn btn-danger btn-sm', 'Delete');
    del.type = 'button';
    del.style.marginLeft = '6px';
    del.addEventListener('click', function () {
      if (window.confirm('Delete "' + a.title + '"? This also removes its reading history.')) {
        W2N.api('DELETE', '/api/admin/news/' + encodeURIComponent(a.id)).then(function () {
          W2N.toast('Article deleted', 'success');
          load();
        }).catch(function (e) { W2N.toast(e.message, 'error'); });
      }
    });
    tdActions.appendChild(edit);
    tdActions.appendChild(del);
    tr.appendChild(tdActions);
    body.appendChild(tr);
  }

  function updateCounter() {
    counter.textContent = summaryField.value.length + ' / 400';
    contentCounter.textContent = contentField.value.length + ' / 6000';
  }

  function openForm(article) {
    state.editingId = article ? article.id : null;
    formTitle.textContent = article ? 'Edit article' : 'New article';
    document.getElementById('fTitle').value = article ? article.title : '';
    summaryField.value = article ? article.summary : '';
    contentField.value = article ? (article.content || '') : '';
    document.getElementById('fCategory').value = article ? article.category : document.getElementById('fCategory').options[0].value;
    document.getElementById('fSource').value = article ? (article.source || '') : '';
    document.getElementById('fImage').value = article ? (article.imageUrl || '') : '';
    formError.classList.add('hidden');
    updateCounter();
    formModal.classList.remove('hidden');
  }

  function closeForm() { formModal.classList.add('hidden'); }

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    formError.classList.add('hidden');
    var payload = {
      title: document.getElementById('fTitle').value,
      summary: summaryField.value,
      content: contentField.value,
      category: document.getElementById('fCategory').value,
      source: document.getElementById('fSource').value,
      imageUrl: document.getElementById('fImage').value
    };
    var request = state.editingId
      ? W2N.api('PUT', '/api/admin/news/' + encodeURIComponent(state.editingId), payload)
      : W2N.api('POST', '/api/admin/news', payload);
    var button = form.querySelector('button[type=submit]');
    button.disabled = true;
    request.then(function () {
      closeForm();
      W2N.toast(state.editingId ? 'Article updated' : 'Article published', 'success');
      load();
    }).catch(function (err) {
      formError.textContent = err.message;
      formError.classList.remove('hidden');
    }).then(function () { button.disabled = false; });
  });

  summaryField.addEventListener('input', updateCounter);
  contentField.addEventListener('input', updateCounter);
  document.getElementById('formClose').addEventListener('click', closeForm);
  document.getElementById('formCancel').addEventListener('click', closeForm);
  formModal.addEventListener('click', function (e) { if (e.target === formModal) { closeForm(); } });
  newBtn.addEventListener('click', function () { openForm(null); });

  document.getElementById('adminSearchForm').addEventListener('submit', function (e) {
    e.preventDefault();
    state.q = searchInput.value.trim();
    state.page = 0;
    load();
  });
  categorySelect.addEventListener('change', function () {
    state.category = categorySelect.value;
    state.page = 0;
    load();
  });
  prev.addEventListener('click', function () { state.page = Math.max(0, state.page - 1); load(); });
  next.addEventListener('click', function () { state.page += 1; load(); });

  load();
  setInterval(function () { if (!document.hidden && formModal.classList.contains('hidden')) { load(); } }, 2000);
})();
