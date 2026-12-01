<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, java.math.BigDecimal, java.text.NumberFormat, java.util.Locale, modelo.ResumenCartera, modelo.Usuario, modelo.enums.Rol, util.Sesion"%>
<%
    NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "HN"));
    List<ResumenCartera> cartera = (List<ResumenCartera>) request.getAttribute("cartera");
    if (cartera == null) cartera = new ArrayList<>();
    int clientesActivos = request.getAttribute("clientesActivos") == null ? 0 : (Integer)request.getAttribute("clientesActivos");
    int totalPrestamos = request.getAttribute("totalPrestamos") == null ? 0 : (Integer)request.getAttribute("totalPrestamos");
    int prestamosVigentes = request.getAttribute("prestamosVigentes") == null ? 0 : (Integer)request.getAttribute("prestamosVigentes");
    int prestamosEnMora = request.getAttribute("prestamosEnMora") == null ? 0 : (Integer)request.getAttribute("prestamosEnMora");
    BigDecimal montoColocado = request.getAttribute("montoColocado") == null ? BigDecimal.ZERO : (BigDecimal)request.getAttribute("montoColocado");
    BigDecimal saldoPendiente = request.getAttribute("saldoPendiente") == null ? BigDecimal.ZERO : (BigDecimal)request.getAttribute("saldoPendiente");
    String nombreUsuario = "Usuario";
    Object usuario = session.getAttribute("usuario");
    if (usuario != null) nombreUsuario = usuario.toString();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Panel principal | CrediManager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="<%=request.getContextPath()%>/assets/css/dashboard.css" rel="stylesheet">
</head>
<body>
<div class="app-shell">
    <aside class="sidebar" id="sidebar">
        <a class="brand" href="<%=request.getContextPath()%>/tablero">
            <span class="brand-mark"><i class="bi bi-wallet2"></i></span>
            <span>Credi<span class="brand-light">Manager</span></span>
        </a>
        <div class="menu-caption">MENÚ PRINCIPAL</div>
        <nav class="side-nav">
            <a class="nav-link active" href="<%=request.getContextPath()%>/tablero"><i class="bi bi-grid-1x2-fill"></i><span>Dashboard</span></a>
            <% Usuario menuUser=Sesion.actual(request); Rol menuRole=menuUser==null?null:menuUser.getRol(); %>
            <% if(menuRole==Rol.ADMIN || menuRole==Rol.ASESOR){ %>
            <a class="nav-link" href="<%=request.getContextPath()%>/clientes?accion=listar"><i class="bi bi-people"></i><span>Clientes</span></a>
            <a class="nav-link" href="<%=request.getContextPath()%>/prestamos?accion=listar"><i class="bi bi-cash-stack"></i><span>Préstamos</span></a>
            <a class="nav-link" href="<%=request.getContextPath()%>/simulador"><i class="bi bi-calculator"></i><span>Simulador</span></a>
            <a class="nav-link" href="<%=request.getContextPath()%>/garantias"><i class="bi bi-shield-check"></i><span>Garantías y fiadores</span></a>
            <% } %>
            <% if(menuRole==Rol.ADMIN || menuRole==Rol.CAJERO){ %>
            <a class="nav-link" href="<%=request.getContextPath()%>/pagos?accion=listar"><i class="bi bi-receipt"></i><span>Pagos</span></a>
            <a class="nav-link" href="<%=request.getContextPath()%>/reportes"><i class="bi bi-bar-chart"></i><span>Reportes</span></a>
            <% } %>
            <% if(menuRole==Rol.ADMIN){ %>
            <a class="nav-link" href="<%=request.getContextPath()%>/tipos?accion=listar"><i class="bi bi-tags"></i><span>Tipos de préstamo</span></a>
            <a class="nav-link" href="<%=request.getContextPath()%>/usuarios?accion=listar"><i class="bi bi-person-gear"></i><span>Usuarios</span></a>
            <% } %>
        </nav>
        <div class="sidebar-bottom">
            <a class="nav-link" href="<%=request.getContextPath()%>/perfil"><i class="bi bi-person-circle"></i><span>Mi perfil</span></a>
            <a class="nav-link logout" href="<%=request.getContextPath()%>/login?accion=salir"><i class="bi bi-box-arrow-left"></i><span>Cerrar sesión</span></a>
            <div class="sidebar-version">CrediManager <span>•</span> Panel administrativo</div>
        </div>
    </aside>

    <main class="main-content">
        <header class="topbar">
            <button class="mobile-menu" id="menuToggle" aria-label="Abrir menú"><i class="bi bi-list"></i></button>
            <div class="breadcrumb-text">Inicio <i class="bi bi-chevron-right"></i> <strong>Dashboard</strong></div>
            <div class="topbar-user">
                <div class="topbar-date"><i class="bi bi-calendar3"></i> <span id="today"></span></div>
                <div class="avatar"><i class="bi bi-person-fill"></i></div>
                <div class="user-meta"><strong><%=nombreUsuario%></strong><small>Sesión activa</small></div>
            </div>
        </header>

        <section class="page-content">
            <div class="welcome-row">
                <div>
                    <p class="eyebrow">RESUMEN GENERAL</p>
                    <h1>Panel principal</h1>
                    <p class="subtitle">Bienvenido a CrediManager. Aquí tienes el estado actual de tu cartera.</p>
                </div>
                <a class="btn-refresh" href="<%=request.getContextPath()%>/tablero"><i class="bi bi-arrow-clockwise"></i> Actualizar datos</a>
            </div>

            <% if (request.getAttribute("errorDashboard") != null) { %>
                <div class="alert alert-warning"><i class="bi bi-exclamation-triangle me-2"></i><%=request.getAttribute("errorDashboard")%></div>
            <% } %>

            <div class="stats-grid">
                <article class="stat-card">
                    <div class="stat-top"><span class="stat-icon icon-blue"><i class="bi bi-people-fill"></i></span><span class="stat-tag">CLIENTES</span></div>
                    <div class="stat-value"><%=clientesActivos%></div><div class="stat-label">Clientes activos</div>
                    <div class="stat-foot"><i class="bi bi-person-check"></i> Registrados en el sistema</div>
                </article>
                <article class="stat-card">
                    <div class="stat-top"><span class="stat-icon icon-purple"><i class="bi bi-files"></i></span><span class="stat-tag">CARTERA</span></div>
                    <div class="stat-value"><%=totalPrestamos%></div><div class="stat-label">Total de préstamos</div>
                    <div class="stat-foot"><i class="bi bi-clipboard-check"></i> Todos los estados</div>
                </article>
                <article class="stat-card">
                    <div class="stat-top"><span class="stat-icon icon-green"><i class="bi bi-cash-coin"></i></span><span class="stat-tag">VIGENTES</span></div>
                    <div class="stat-value"><%=prestamosVigentes%></div><div class="stat-label">Préstamos vigentes</div>
                    <div class="stat-foot"><i class="bi bi-check-circle"></i> Activos y en mora</div>
                </article>
                <article class="stat-card">
                    <div class="stat-top"><span class="stat-icon icon-orange"><i class="bi bi-exclamation-circle"></i></span><span class="stat-tag">ATENCIÓN</span></div>
                    <div class="stat-value"><%=prestamosEnMora%></div><div class="stat-label">Préstamos en mora</div>
                    <div class="stat-foot"><i class="bi bi-clock-history"></i> Requieren seguimiento</div>
                </article>
            </div>

            <div class="overview-grid">
                <section class="panel chart-panel">
                    <div class="panel-heading">
                        <div><h2>Préstamos por estado</h2><p>Distribución de la cartera registrada</p></div>
                        <span class="heading-icon"><i class="bi bi-pie-chart"></i></span>
                    </div>
                    <div class="chart-wrap">
                        <canvas id="loanChart" aria-label="Gráfico de préstamos por estado"></canvas>
                        <% if (cartera.isEmpty()) { %><div class="empty-chart">Todavía no hay datos de préstamos para mostrar.</div><% } %>
                    </div>
                    <div class="chart-legend">
                        <% for (ResumenCartera fila : cartera) { %>
                            <div class="legend-item"><span class="legend-dot"></span><span><%=fila.getEstado().getDescripcion()%></span><strong><%=fila.getCantidad()%></strong></div>
                        <% } %>
                    </div>
                </section>

                <section class="panel portfolio-panel">
                    <div class="panel-heading">
                        <div><h2>Resumen de cartera</h2><p>Montos acumulados de los préstamos</p></div>
                        <span class="heading-icon"><i class="bi bi-wallet"></i></span>
                    </div>
                    <div class="amount-block">
                        <span>Monto total prestado</span>
                        <strong><%=moneda.format(montoColocado)%></strong>
                        <small>Capital registrado en la cartera</small>
                    </div>
                    <div class="amount-divider"></div>
                    <div class="amount-block">
                        <span>Saldo pendiente</span>
                        <strong class="pending-amount"><%=moneda.format(saldoPendiente)%></strong>
                        <small>Saldo por recuperar</small>
                    </div>
                    <a class="panel-action" href="<%=request.getContextPath()%>/reportes">Consultar reportes <i class="bi bi-arrow-right"></i></a>
                </section>
            </div>

            <section class="panel table-panel">
                <div class="panel-heading">
                    <div><h2>Detalle por estado</h2><p>Indicadores agrupados según el estado de cada préstamo</p></div>
                    <span class="table-count"><%=cartera.size()%> estados</span>
                </div>
                <div class="table-responsive">
                    <table class="table align-middle">
                        <thead><tr><th>Estado</th><th class="text-end">Cantidad</th><th class="text-end">Monto prestado</th><th class="text-end">Saldo pendiente</th></tr></thead>
                        <tbody>
                        <% if (cartera.isEmpty()) { %>
                            <tr><td colspan="4" class="text-center empty-row">No hay información disponible.</td></tr>
                        <% } else { for (ResumenCartera fila : cartera) { %>
                            <tr>
                                <td><span class="status-pill status-<%=fila.getEstado().name().toLowerCase()%>"><%=fila.getEstado().getDescripcion()%></span></td>
                                <td class="text-end fw-semibold"><%=fila.getCantidad()%></td>
                                <td class="text-end"><%=moneda.format(fila.getMontoPrestado())%></td>
                                <td class="text-end fw-semibold"><%=moneda.format(fila.getSaldoPendiente())%></td>
                            </tr>
                        <% }} %>
                        </tbody>
                    </table>
                </div>
            </section>
            <footer class="page-footer">© <%=java.time.Year.now().getValue()%> CrediManager. Sistema de gestión de créditos.</footer>
        </section>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>
<script>
    document.getElementById('today').textContent = new Intl.DateTimeFormat('es-HN', {weekday:'long', day:'numeric', month:'long', year:'numeric'}).format(new Date());
    const toggle = document.getElementById('menuToggle');
    toggle.addEventListener('click', () => document.getElementById('sidebar').classList.toggle('show'));
    const labels = [<% for(int i=0;i<cartera.size();i++){ if(i>0) out.print(","); out.print("\""+cartera.get(i).getEstado().getDescripcion()+"\""); } %>];
    const values = [<% for(int i=0;i<cartera.size();i++){ if(i>0) out.print(","); out.print(cartera.get(i).getCantidad()); } %>];
    if (document.getElementById('loanChart') && values.length) {
        new Chart(document.getElementById('loanChart'), {
            type: 'doughnut',
            data: { labels, datasets: [{ data: values, backgroundColor: ['#4263eb','#16a675','#f59f00','#e8590c','#845ef7','#adb5bd'], borderWidth: 0, hoverOffset: 7 }] },
            options: { responsive: true, maintainAspectRatio: false, cutout: '70%',
                plugins: { legend: { display: false }, tooltip: { callbacks: { label: (ctx) => ` ${ctx.label}: ${ctx.raw} préstamo(s)` } } } }
        });
    }
</script>
</body>
</html>
