        </section>
        <footer class="page-footer">
            © <%=java.time.Year.now().getValue()%> <strong>CrediManager</strong> · Sistema integral de gestión de préstamos y cartera crediticia.
        </footer>
    </main>
</div>
<script>
    (function () {
        const toggle = document.getElementById('menuToggle');
        const sidebar = document.getElementById('sidebar');
        const backdrop = document.getElementById('sidebarBackdrop');
        function cerrarMenu() {
            if (sidebar) sidebar.classList.remove('show');
            if (backdrop) backdrop.classList.remove('show');
        }
        if (toggle && sidebar) {
            toggle.addEventListener('click', function () {
                const abierto = sidebar.classList.toggle('show');
                if (backdrop) backdrop.classList.toggle('show', abierto);
            });
        }
        if (backdrop) {
            backdrop.addEventListener('click', cerrarMenu);
        }
        const dateEl = document.getElementById('topbarDate');
        if (dateEl) {
            dateEl.textContent = new Intl.DateTimeFormat('es-HN', {
                weekday: 'short', day: 'numeric', month: 'short', year: 'numeric'
            }).format(new Date());
        }
    })();
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="<%=request.getContextPath()%>/assets/js/validaciones.js"></script>
</body>
</html>
