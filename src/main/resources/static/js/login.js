/* Login form */
(function () {
  'use strict';
  var W2N = window.W2N;
  var form = document.getElementById('loginForm');
  var errorBox = document.getElementById('formError');

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    errorBox.classList.add('hidden');
    var button = form.querySelector('button[type=submit]');
    button.disabled = true;
    button.textContent = 'Logging in & syncing news...';
    W2N.api('POST', '/api/auth/login', {
      email: document.getElementById('email').value,
      password: document.getElementById('password').value
    }).then(function (user) {
      window.location.href = W2N.ctx + (user.role === 'ADMIN' ? '/admin/dashboard' : '/feed');
    }).catch(function (err) {
      errorBox.textContent = err.message;
      errorBox.classList.remove('hidden');
      button.disabled = false;
      button.textContent = 'Log in';
    });
  });
})();
