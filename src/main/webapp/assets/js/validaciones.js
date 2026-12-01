(function () {
  'use strict';
  document.querySelectorAll('form').forEach(function (form) {
    const camposObligatorios = form.querySelectorAll('[required]');
    if (camposObligatorios.length) {
      form.addEventListener('submit', function (event) {
        if (!form.checkValidity()) {
          event.preventDefault();
          event.stopPropagation();
          const primero = form.querySelector(':invalid');
          if (primero) primero.focus();
        }
        form.classList.add('was-validated');
      }, false);
    }
  });
  document.querySelectorAll('[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (!window.confirm(form.getAttribute('data-confirm'))) event.preventDefault();
    });
  });
})();
