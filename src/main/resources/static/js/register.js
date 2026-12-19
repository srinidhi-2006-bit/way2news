/* Registration form */
(function () {
  'use strict';
  var W2N = window.W2N;
  var form = document.getElementById('registerForm');
  var errorBox = document.getElementById('formError');
  var locBtn = document.getElementById('useCurrentLocReg');
  var areaInput = document.getElementById('localArea');
  if (locBtn && areaInput && W2N.detectCurrentLocation) {
    locBtn.addEventListener('click', function () { W2N.detectCurrentLocation(areaInput, locBtn); });
  }

  document.querySelectorAll('#signupChips .chip').forEach(function (chip) {
    chip.addEventListener('click', function () { chip.classList.toggle('active'); });
  });

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    errorBox.classList.add('hidden');
    var localArea = document.getElementById('localArea').value.trim();
    if (!localArea) {
      errorBox.textContent = 'Please enter your local area or city';
      errorBox.classList.remove('hidden');
      return;
    }
    var preferredLanguage = document.getElementById('preferredLanguage').value || 'English';
    var categories = [];
    document.querySelectorAll('#signupChips .chip.active').forEach(function (c) {
      categories.push(c.getAttribute('data-category'));
    });
    var button = form.querySelector('button[type=submit]');
    button.disabled = true;
    button.textContent = 'Creating account & fetching news...';
    W2N.api('POST', '/api/auth/register', {
      name: document.getElementById('name').value,
      email: document.getElementById('email').value,
      password: document.getElementById('password').value,
      localArea: localArea,
      preferredLanguage: preferredLanguage,
      categories: categories
    }).then(function () {
      try { localStorage.setItem('w2n_lang', preferredLanguage); } catch (ex) {}
      window.location.href = W2N.ctx + (categories.length ? '/feed' : '/preferences');
    }).catch(function (err) {
      errorBox.textContent = err.message;
      errorBox.classList.remove('hidden');
      button.disabled = false;
      button.textContent = 'Sign up';
    });
  });
})();
