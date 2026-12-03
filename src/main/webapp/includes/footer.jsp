<%@page contentType="text/html" pageEncoding="UTF-8"%>
        </section>
        <footer class="page-footer">
            © <%=java.time.Year.now().getValue()%> <strong>CrediManager</strong> · Sistema integral de gestión de préstamos y cartera crediticia.
        </footer>
    </main>
</div>
<script>
    (function () {
        // Menú compacto (pantallas pequeñas)
        const toggle = document.getElementById('menuToggle');
        const menu = document.getElementById('topnavMenu');
        if (toggle && menu) {
            toggle.addEventListener('click', function () {
                const abierto = menu.classList.toggle('show');
                toggle.setAttribute('aria-expanded', abierto ? 'true' : 'false');
                toggle.innerHTML = abierto ? '<i class="bi bi-x-lg"></i>' : '<i class="bi bi-list"></i>';
            });
        }

        const dateEl = document.getElementById('topbarDate');
        if (dateEl) {
            dateEl.textContent = new Intl.DateTimeFormat('es-HN', {
                weekday: 'short', day: 'numeric', month: 'short', year: 'numeric'
            }).format(new Date());
        }

        // Vista de lista + panel: al elegir una fila se muestra su detalle a la derecha
        const panel = document.getElementById('detailPanel');
        const cuerpo = document.getElementById('detailBody');
        const filas = document.querySelectorAll('[data-detalle]');
        function mostrar(fila) {
            const plantilla = document.getElementById(fila.getAttribute('data-detalle'));
            if (!plantilla || !cuerpo) return;
            cuerpo.replaceChildren(plantilla.content.cloneNode(true));
            filas.forEach(function (f) { f.classList.remove('selected'); f.setAttribute('aria-selected', 'false'); });
            fila.classList.add('selected');
            fila.setAttribute('aria-selected', 'true');
        }
        filas.forEach(function (fila) {
            fila.addEventListener('click', function (e) {
                if (e.target.closest('a, button, form, input, select')) return;
                mostrar(fila);
                if (panel) panel.classList.add('open');
            });
            fila.addEventListener('keydown', function (e) {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    mostrar(fila);
                    if (panel) panel.classList.add('open');
                }
            });
        });
        if (panel) {
            panel.addEventListener('click', function (e) {
                if (e.target.closest('[data-cerrar-panel]')) panel.classList.remove('open');
            });
            // En pantallas anchas se abre el primer registro para no dejar el panel vacío
            if (filas.length && window.matchMedia('(min-width: 1200px)').matches) {
                mostrar(filas[0]);
            }
        }
    })();
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<%=request.getContextPath()%>/assets/js/validaciones.js"></script>
</body>
</html>
