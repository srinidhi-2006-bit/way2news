/* Article page: format the date and record the reading event once */
(function () {
  'use strict';
  var W2N = window.W2N;
  var time = document.getElementById('articleTime');
  if (time) {
    time.textContent = W2N.formatDate(time.getAttribute('data-iso'));
  }
  var id = document.getElementById('articleId');
  if (id) {
    W2N.logRead(id.value, 2);   // opening the full page = stronger interest signal
  }
})();
