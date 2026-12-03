/*
 * CrediManager - Validación de formularios en el navegador.
 * Cuando un campo no es válido se muestra SIEMPRE el motivo debajo del campo
 * y un aviso arriba del formulario con la lista de campos por corregir.
 * El servidor vuelve a validar todo (estas ayudas solo evitan envíos con errores).
 */
(function () {
  'use strict';

  var PATRON_IDENTIDAD = '[0-9]{4}-[0-9]{4}-[0-9]{5}';
  var PATRON_TELEFONO = '[0-9]{4}-?[0-9]{4}';
  var PATRON_USUARIO = '[a-z0-9._]{4,30}';

  function soloDigitos(valor) {
    return (valor || '').replace(/\D/g, '');
  }

  /* Pone los guiones de la identidad (0801-1990-12345) cuando se escriben los 13 dígitos seguidos. */
  function formatearIdentidad(campo) {
    var d = soloDigitos(campo.value);
    if (d.length === 13) {
      campo.value = d.slice(0, 4) + '-' + d.slice(4, 8) + '-' + d.slice(8);
    }
  }

  /* Pone el guion del teléfono (9557-7862) cuando se escriben 8 dígitos seguidos. */
  function formatearTelefono(campo) {
    var d = soloDigitos(campo.value);
    if (d.length === 8 && campo.value.indexOf('-') < 0) {
      campo.value = d.slice(0, 4) + '-' + d.slice(4);
    }
  }

  /* Nombre visible del campo, tomado de su etiqueta. */
  function nombreCampo(campo) {
    var etiqueta = campo.id ? document.querySelector('label[for="' + campo.id + '"]') : null;
    if (!etiqueta) {
      var contenedor = campo.closest('.col, [class*="col-"], .mb-3, .form-group');
      etiqueta = contenedor ? contenedor.querySelector('label') : null;
    }
    var texto = etiqueta ? etiqueta.textContent : (campo.getAttribute('placeholder') || campo.name || 'Campo');
    return texto.replace(/\*/g, '').replace(/\s+/g, ' ').trim();
  }

  /* Explica en palabras por qué el campo no es válido. */
  function mensajeDe(campo) {
    var v = campo.validity;
    var patron = campo.getAttribute('pattern');
    if (campo.dataset.error && !v.valueMissing) return campo.dataset.error;
    if (v.valueMissing) {
      return campo.tagName === 'SELECT' ? 'Selecciona una opción.' : 'Este campo es obligatorio.';
    }
    if (v.badInput) return 'Escribe solo números.';
    if (v.patternMismatch) {
      if (patron === PATRON_IDENTIDAD) {
        var n = soloDigitos(campo.value).length;
        return 'La identidad debe tener 13 dígitos con el formato 0801-1990-12345'
            + (n !== 13 ? ' (escribiste ' + n + ' dígito' + (n === 1 ? '' : 's') + ').' : '.');
      }
      if (patron === PATRON_TELEFONO) {
        return 'El teléfono debe tener 8 dígitos, por ejemplo 9557-7862.';
      }
      if (patron === PATRON_USUARIO) {
        return 'Usa de 4 a 30 caracteres: letras minúsculas, números, punto o guion bajo.';
      }
      return campo.getAttribute('title') || 'El formato no es válido.';
    }
    if (v.typeMismatch) {
      return campo.type === 'email' ? 'Escribe un correo válido, por ejemplo nombre@correo.com.' : 'El formato no es válido.';
    }
    if (v.rangeUnderflow) return 'El valor mínimo permitido es ' + campo.min + '.';
    if (v.rangeOverflow) return 'El valor máximo permitido es ' + campo.max + '.';
    if (v.stepMismatch) {
      return campo.step && campo.step.indexOf('.') >= 0 ? 'Usa como máximo 2 decimales.' : 'Escribe un número entero.';
    }
    if (v.tooShort) return 'Escribe al menos ' + campo.minLength + ' caracteres.';
    if (v.tooLong) return 'Escribe como máximo ' + campo.maxLength + ' caracteres.';
    return campo.validationMessage || 'Revisa este campo.';
  }

  /* Muestra u oculta el mensaje debajo del campo. */
  function actualizarCampo(campo) {
    var ancla = campo.closest('.input-group') || campo;
    var aviso = ancla.nextElementSibling;
    if (!aviso || !aviso.classList.contains('campo-error')) {
      aviso = document.createElement('div');
      aviso.className = 'campo-error';
      aviso.setAttribute('role', 'alert');
      ancla.insertAdjacentElement('afterend', aviso);
    }
    if (campo.checkValidity()) {
      aviso.hidden = true;
      aviso.textContent = '';
      campo.removeAttribute('aria-invalid');
      return true;
    }
    aviso.hidden = false;
    aviso.innerHTML = '<i class="bi bi-exclamation-circle"></i> ';
    aviso.appendChild(document.createTextNode(mensajeDe(campo)));
    campo.setAttribute('aria-invalid', 'true');
    return false;
  }

  /* Aviso arriba del formulario con los campos por corregir. */
  function actualizarResumen(form, errores) {
    var resumen = form.querySelector(':scope > .form-resumen-error');
    if (!errores.length) {
      if (resumen) resumen.remove();
      return;
    }
    if (!resumen) {
      resumen = document.createElement('div');
      resumen.className = 'alert alert-danger form-resumen-error col-12';
      resumen.setAttribute('role', 'alert');
      form.insertBefore(resumen, form.firstElementChild);
    }
    resumen.innerHTML = '<i class="bi bi-exclamation-octagon-fill"></i> <strong>No se pudo guardar.</strong> Corrige: ';
    resumen.appendChild(document.createTextNode(errores.join(', ') + '.'));
  }

  function campos(form) {
    return Array.prototype.filter.call(form.elements, function (c) {
      return c.willValidate && c.type !== 'hidden' && c.type !== 'submit' && c.type !== 'button';
    });
  }

  document.querySelectorAll('form').forEach(function (form) {
    if ((form.getAttribute('method') || 'get').toLowerCase() !== 'post') return; // filtros y búsquedas
    var lista = campos(form);
    if (!lista.length) return;

    // Después del primer intento de guardar, los mensajes se actualizan mientras se escribe
    function revisar(campo) {
      if (!form.dataset.revisado) return;
      actualizarCampo(campo);
      actualizarResumen(form, campos(form).filter(function (c) { return !c.validity.valid; }).map(nombreCampo));
    }

    lista.forEach(function (campo) {
      var patron = campo.getAttribute('pattern');
      if (patron === PATRON_IDENTIDAD) campo.addEventListener('blur', function () { formatearIdentidad(campo); revisar(campo); });
      if (patron === PATRON_TELEFONO) campo.addEventListener('blur', function () { formatearTelefono(campo); revisar(campo); });
      ['input', 'change'].forEach(function (evento) {
        campo.addEventListener(evento, function () { revisar(campo); });
      });
    });

    form.addEventListener('submit', function (event) {
      form.dataset.revisado = '1';
      var errores = [];
      var primero = null;
      campos(form).forEach(function (campo) {
        var patron = campo.getAttribute('pattern');
        if (patron === PATRON_IDENTIDAD) formatearIdentidad(campo);
        if (patron === PATRON_TELEFONO) formatearTelefono(campo);
        if (!actualizarCampo(campo)) {
          errores.push(nombreCampo(campo));
          if (!primero) primero = campo;
        }
      });
      actualizarResumen(form, errores);
      form.classList.add('was-validated');
      if (errores.length) {
        event.preventDefault();
        event.stopImmediatePropagation();
        primero.focus();
      }
    }, false);
  });

  document.querySelectorAll('[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (!event.defaultPrevented && !window.confirm(form.getAttribute('data-confirm'))) event.preventDefault();
    });
  });
})();
