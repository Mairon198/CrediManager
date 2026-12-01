
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    Object usuarioMenu = session.getAttribute("usuario");

    String nombreSesion = usuarioMenu == null
            ? "Usuario"
            : usuarioMenu.toString();
%>

<nav class="side-nav">

    <a class="nav-link" href="<%=request.getContextPath()%>/tablero">
        <i class="bi bi-grid-1x2-fill"></i>
        <span>Dashboard</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/clientes?accion=listar">
        <i class="bi bi-people"></i>
        <span>Clientes</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/prestamos?accion=listar">
        <i class="bi bi-cash-stack"></i>
        <span>Préstamos</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/prestamos?accion=plan-pagos">
        <i class="bi bi-calendar2-week"></i>
        <span>Plan de pagos</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/pagos?accion=listar">
        <i class="bi bi-receipt"></i>
        <span>Pagos</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/tipos?accion=listar">
        <i class="bi bi-tags"></i>
        <span>Tipos de préstamo</span>
    </a>

    <a class="nav-link" href="<%=request.getContextPath()%>/usuarios?accion=listar">
        <i class="bi bi-person-gear"></i>
        <span>Usuarios</span>
    </a>

</nav>

<div class="sidebar-bottom">

    <a class="nav-link" href="<%=request.getContextPath()%>/perfil">
        <i class="bi bi-person-circle"></i>
        <span>Mi perfil</span>
    </a>

    <a class="nav-link logout" href="<%=request.getContextPath()%>/login?accion=salir">
        <i class="bi bi-box-arrow-left"></i>
        <span>Cerrar sesión</span>
    </a>

    <div class="sidebar-version">
        CrediManager • Panel administrativo
    </div>

</div>
</aside>

<main class="main-content">

    <header class="topbar">

        <button class="mobile-menu" id="menuToggle" aria-label="Abrir menú">
            <i class="bi bi-list"></i>
        </button>

        <div class="breadcrumb-text">
            CrediManager
            <i class="bi bi-chevron-right"></i>
            <strong>
                <%=request.getAttribute("tituloPagina") == null
                    ? "Administración"
                    : request.getAttribute("tituloPagina")%>
            </strong>
        </div>

        <div class="topbar-user">

            <div class="avatar">
                <i class="bi bi-person-fill"></i>
            </div>

            <div class="user-meta">
                <strong><%=nombreSesion%></strong>
                <small>Sesión activa</small>
            </div>

        </div>

    </header>

    <section class="page-content">
