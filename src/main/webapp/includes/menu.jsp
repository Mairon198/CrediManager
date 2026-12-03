<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,modelo.enums.Rol,util.Sesion,util.Web"%>
<%
    Usuario usuarioMenu = Sesion.actual(request);
    Rol rolMenu = usuarioMenu == null ? null : usuarioMenu.getRol();
    String ctxMenu = request.getContextPath();
    String uriActual = request.getRequestURI();
    String accionMenu = request.getParameter("accion");
    String tituloTop = (String) request.getAttribute("tituloPagina");
    if (tituloTop == null) {
        tituloTop = "Administración";
    }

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
%>
        <nav class="side-nav">
            <a class="nav-link <%=esTablero ? "active" : ""%>" href="<%=ctxMenu%>/tablero">
                <i class="bi bi-grid-1x2-fill"></i><span>Dashboard</span>
            </a>

            <% if (rolMenu == Rol.ADMIN || rolMenu == Rol.ASESOR) { %>
            <a class="nav-link <%=esClientes ? "active" : ""%>" href="<%=ctxMenu%>/clientes?accion=listar">
                <i class="bi bi-people"></i><span>Clientes</span>
            </a>
            <a class="nav-link <%=esPrestamos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=listar">
                <i class="bi bi-cash-stack"></i><span>Préstamos</span>
            </a>
            <a class="nav-link <%=esSimulador ? "active" : ""%>" href="<%=ctxMenu%>/simulador">
                <i class="bi bi-calculator"></i><span>Simulador</span>
            </a>
            <a class="nav-link <%=esGarantias ? "active" : ""%>" href="<%=ctxMenu%>/garantias">
                <i class="bi bi-shield-check"></i><span>Garantías y fiadores</span>
            </a>
            <a class="nav-link <%=esPlanPagos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=plan-pagos">
                <i class="bi bi-calendar2-week"></i><span>Plan de pagos</span>
            </a>
            <% } else if (rolMenu == Rol.CAJERO) { %>
            <a class="nav-link <%=esPlanPagos ? "active" : ""%>" href="<%=ctxMenu%>/prestamos?accion=plan-pagos">
                <i class="bi bi-calendar2-week"></i><span>Plan de pagos</span>
            </a>
            <% } %>

            <% if (rolMenu == Rol.ADMIN || rolMenu == Rol.CAJERO) { %>
            <a class="nav-link <%=esPagos ? "active" : ""%>" href="<%=ctxMenu%>/pagos?accion=listar">
                <i class="bi bi-receipt"></i><span>Pagos y cobros</span>
            </a>
            <% } %>

            <% if (rolMenu != null) { %>
            <a class="nav-link <%=esReportes ? "active" : ""%>" href="<%=ctxMenu%>/reportes">
                <i class="bi bi-file-earmark-bar-graph"></i><span>Reportes PDF</span>
            </a>
            <% } %>

            <% if (rolMenu == Rol.ADMIN) { %>
            <div class="menu-caption mt-2">CONFIGURACIÓN</div>
            <a class="nav-link <%=esTipos ? "active" : ""%>" href="<%=ctxMenu%>/tipos?accion=listar">
                <i class="bi bi-tags"></i><span>Tipos de préstamo</span>
            </a>
            <a class="nav-link <%=esUsuarios ? "active" : ""%>" href="<%=ctxMenu%>/usuarios?accion=listar">
                <i class="bi bi-person-gear"></i><span>Usuarios</span>
            </a>
            <% } %>
        </nav>

        <div class="sidebar-bottom">
            <a class="nav-link <%=esPerfil ? "active" : ""%>" href="<%=ctxMenu%>/perfil">
                <i class="bi bi-person-circle"></i><span>Mi perfil</span>
            </a>
            <a class="nav-link logout" href="<%=ctxMenu%>/login?accion=salir">
                <i class="bi bi-box-arrow-left"></i><span>Cerrar sesión</span>
            </a>
            <div class="sidebar-version">
                <i class="bi bi-shield-lock-fill text-primary"></i>
                <span>CrediManager • Edición Empresarial</span>
            </div>
        </div>
    </aside>

    <main class="main-content">
        <header class="topbar">
            <button class="mobile-menu" id="menuToggle" type="button" aria-label="Abrir menú">
                <i class="bi bi-list"></i>
            </button>
            <div class="breadcrumb-text">
                <span>CrediManager</span>
                <i class="bi bi-chevron-right"></i>
                <strong><%=Web.esc(tituloTop)%></strong>
            </div>
            <div class="topbar-user">
                <div class="topbar-date">
                    <i class="bi bi-calendar3"></i>
                    <span id="topbarDate"></span>
                </div>
                <a class="user-pill" href="<%=ctxMenu%>/perfil" title="Ver mi perfil">
                    <div class="avatar"><%=Web.esc(iniciales)%></div>
                    <div class="user-meta">
                        <strong><%=Web.esc(nombreCompletoMenu)%></strong>
                        <small><%=Web.esc(rolMenu == null ? "Sesión activa" : rolMenu.getDescripcion())%></small>
                    </div>
                </a>
            </div>
        </header>
        <section class="page-content">
