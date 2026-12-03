<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,modelo.enums.Rol,util.Sesion,util.Web"%>
<%
    Usuario usuarioMenu = Sesion.actual(request);
    Rol rolMenu = usuarioMenu == null ? null : usuarioMenu.getRol();
    String ctxMenu = request.getContextPath();
    String uriActual = request.getRequestURI();
    String accionMenu = request.getParameter("accion");

    String nombreCompletoMenu = usuarioMenu == null ? "Usuario" : usuarioMenu.getNombreCompleto();
    String iniciales = "U";
    if (nombreCompletoMenu != null && !nombreCompletoMenu.isBlank()) {
        String[] partes = nombreCompletoMenu.trim().split("\\s+");
        iniciales = partes.length > 1
                ? ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase()
                : ("" + partes[0].charAt(0)).toUpperCase();
    }

    boolean esTablero = uriActual.contains("/tablero") || uriActual.contains("/dashboard");
    boolean esClientes = uriActual.contains("/clientes");
    boolean esPlanPagos = uriActual.contains("/prestamos") && "plan-pagos".equalsIgnoreCase(accionMenu)
            || uriActual.contains("plan-pagos.jsp");
    boolean esPrestamos = uriActual.contains("/prestamos") && !esPlanPagos;
    boolean esSimulador = uriActual.contains("/simulador");
    boolean esGarantias = uriActual.contains("/garantias");
    boolean esPagos = uriActual.contains("/pagos");
    boolean esReportes = uriActual.contains("/reportes");
    boolean esTipos = uriActual.contains("/tipos");
    boolean esUsuarios = uriActual.contains("/usuarios");
    boolean esPerfil = uriActual.contains("/perfil");
    boolean esCartera = esClientes || esPrestamos || esSimulador || esGarantias || esPlanPagos;
    boolean esCobranza = esPagos || esReportes;
    boolean esConfig = esTipos || esUsuarios;
%>
            <nav class="topnav-menu" id="topnavMenu" aria-label="Menú principal">
                <a class="nav-top <%=esTablero ? "active" : ""%>" href="<%=ctxMenu%>/tablero">
                    <i class="bi bi-grid-1x2"></i><span>Dashboard</span>
                </a>

                <% if (rolMenu == Rol.ADMIN || rolMenu == Rol.ASESOR) { %>
                <div class="dropdown">
                    <button class="nav-top dropdown-toggle <%=esCartera ? "active" : ""%>" type="button"
                            data-bs-toggle="dropdown" data-bs-display="static" aria-expanded="false">
                        <i class="bi bi-briefcase"></i><span>Cartera</span>
                    </button>
                    <ul class="dropdown-menu nav-drop">
                        <li><a class="dropdown-item <%=esClientes ? "active" : ""%>" href="<%=ctxMenu%>/clientes?accion=listar">
                            <i class="bi bi-people"></i><span><strong>Clientes</strong><small>Expedientes de los acreditados</small></span></a></li>
                        <li><a class="dropdown-item <%=esPrestamos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=listar">
                            <i class="bi bi-cash-stack"></i><span><strong>Préstamos</strong><small>Solicitudes, aprobación y desembolso</small></span></a></li>
                        <li><a class="dropdown-item <%=esPlanPagos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=plan-pagos">
                            <i class="bi bi-calendar2-week"></i><span><strong>Plan de pagos</strong><small>Calendario de cuotas por préstamo</small></span></a></li>
                        <li><a class="dropdown-item <%=esGarantias ? "active" : ""%>" href="<%=ctxMenu%>/garantias">
                            <i class="bi bi-shield-check"></i><span><strong>Garantías y fiadores</strong><small>Respaldos de cada préstamo</small></span></a></li>
                        <li><a class="dropdown-item <%=esSimulador ? "active" : ""%>" href="<%=ctxMenu%>/simulador">
                            <i class="bi bi-calculator"></i><span><strong>Simulador</strong><small>Calcula la cuota antes de solicitar</small></span></a></li>
                    </ul>
                </div>
                <% } else if (rolMenu == Rol.CAJERO) { %>
                <a class="nav-top <%=esPlanPagos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=plan-pagos">
                    <i class="bi bi-calendar2-week"></i><span>Plan de pagos</span>
                </a>
                <% } %>

                <% if (rolMenu != null) { %>
                <div class="dropdown">
                    <button class="nav-top dropdown-toggle <%=esCobranza ? "active" : ""%>" type="button"
                            data-bs-toggle="dropdown" data-bs-display="static" aria-expanded="false">
                        <i class="bi bi-receipt"></i><span>Cobranza</span>
                    </button>
                    <ul class="dropdown-menu nav-drop">
                        <% if (rolMenu == Rol.ADMIN || rolMenu == Rol.CAJERO) { %>
                        <li><a class="dropdown-item <%=esPagos ? "active" : ""%>" href="<%=ctxMenu%>/pagos?accion=listar">
                            <i class="bi bi-cash-coin"></i><span><strong>Pagos y cobros</strong><small>Registrar cobros e historial de recibos</small></span></a></li>
                        <% } %>
                        <li><a class="dropdown-item <%=esReportes ? "active" : ""%>" href="<%=ctxMenu%>/reportes">
                            <i class="bi bi-file-earmark-bar-graph"></i><span><strong>Reportes PDF</strong><small>Cartera, mora y recaudación</small></span></a></li>
                    </ul>
                </div>
                <% } %>

                <% if (rolMenu == Rol.ADMIN) { %>
                <div class="dropdown">
                    <button class="nav-top dropdown-toggle <%=esConfig ? "active" : ""%>" type="button"
                            data-bs-toggle="dropdown" data-bs-display="static" aria-expanded="false">
                        <i class="bi bi-gear"></i><span>Configuración</span>
                    </button>
                    <ul class="dropdown-menu nav-drop">
                        <li><a class="dropdown-item <%=esTipos ? "active" : ""%>" href="<%=ctxMenu%>/tipos?accion=listar">
                            <i class="bi bi-tags"></i><span><strong>Tipos de préstamo</strong><small>Tasas, montos y plazos</small></span></a></li>
                        <li><a class="dropdown-item <%=esUsuarios ? "active" : ""%>" href="<%=ctxMenu%>/usuarios?accion=listar">
                            <i class="bi bi-person-gear"></i><span><strong>Usuarios</strong><small>Operadores, roles y accesos</small></span></a></li>
                    </ul>
                </div>
                <% } %>
            </nav>

            <div class="topnav-right">
                <div class="topbar-date">
                    <i class="bi bi-calendar3"></i>
                    <span id="topbarDate"></span>
                </div>
                <div class="dropdown">
                    <button class="user-pill dropdown-toggle <%=esPerfil ? "show-active" : ""%>" type="button"
                            data-bs-toggle="dropdown" data-bs-display="static" aria-expanded="false" title="Mi cuenta">
                        <span class="avatar"><%=Web.esc(iniciales)%></span>
                        <span class="user-meta">
                            <strong><%=Web.esc(nombreCompletoMenu)%></strong>
                            <small><%=Web.esc(rolMenu == null ? "Sesión activa" : rolMenu.getDescripcion())%></small>
                        </span>
                    </button>
                    <ul class="dropdown-menu dropdown-menu-end nav-drop user-drop">
                        <li class="user-drop-head">
                            <strong><%=Web.esc(nombreCompletoMenu)%></strong>
                            <small>@<%=Web.esc(usuarioMenu == null ? "" : usuarioMenu.getNombreUsuario())%></small>
                        </li>
                        <li><a class="dropdown-item <%=esPerfil ? "active" : ""%>" href="<%=ctxMenu%>/perfil">
                            <i class="bi bi-person-circle"></i><span><strong>Mi perfil</strong><small>Datos y cambio de contraseña</small></span></a></li>
                        <li><a class="dropdown-item logout" href="<%=ctxMenu%>/login?accion=salir">
                            <i class="bi bi-box-arrow-right"></i><span><strong>Cerrar sesión</strong></span></a></li>
                    </ul>
                </div>
                <button class="mobile-menu" id="menuToggle" type="button" aria-label="Abrir menú"
                        aria-controls="topnavMenu" aria-expanded="false">
                    <i class="bi bi-list"></i>
                </button>
            </div>
        </div>
    </header>

    <main class="main-content">
        <section class="page-content">
