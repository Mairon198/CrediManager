<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,modelo.enums.Rol,util.Sesion,util.Web"%>
<% Usuario usuarioMenu=Sesion.actual(request);Rol rolMenu=usuarioMenu==null?null:usuarioMenu.getRol();String ctxMenu=request.getContextPath(); %>
<nav class="side-nav">
<a class="nav-link" href="<%=ctxMenu%>/tablero"><i class="bi bi-grid-1x2-fill"></i><span>Dashboard</span></a>
<%if(rolMenu==Rol.ADMIN||rolMenu==Rol.ASESOR){%>
<a class="nav-link" href="<%=ctxMenu%>/clientes?accion=listar"><i class="bi bi-people"></i><span>Clientes</span></a>
<a class="nav-link" href="<%=ctxMenu%>/prestamos?accion=listar"><i class="bi bi-cash-stack"></i><span>Préstamos</span></a>
<a class="nav-link" href="<%=ctxMenu%>/simulador"><i class="bi bi-calculator"></i><span>Simulador</span></a>
<a class="nav-link" href="<%=ctxMenu%>/garantias"><i class="bi bi-shield-check"></i><span>Garantías y fiadores</span></a>
<a class="nav-link" href="<%=ctxMenu%>/prestamos?accion=plan-pagos"><i class="bi bi-calendar2-week"></i><span>Plan de pagos</span></a>
<%}%>
<%if(rolMenu==Rol.ADMIN||rolMenu==Rol.CAJERO){%>
<a class="nav-link" href="<%=ctxMenu%>/pagos?accion=listar"><i class="bi bi-receipt"></i><span>Pagos</span></a>
<a class="nav-link" href="<%=ctxMenu%>/reportes"><i class="bi bi-bar-chart"></i><span>Reportes</span></a>
<%}%>
<%if(rolMenu==Rol.ADMIN){%>
<a class="nav-link" href="<%=ctxMenu%>/tipos?accion=listar"><i class="bi bi-tags"></i><span>Tipos de préstamo</span></a>
<a class="nav-link" href="<%=ctxMenu%>/usuarios?accion=listar"><i class="bi bi-person-gear"></i><span>Usuarios</span></a>
<%}%>
</nav><div class="sidebar-bottom"><a class="nav-link" href="<%=ctxMenu%>/perfil"><i class="bi bi-person-circle"></i><span>Mi perfil</span></a><a class="nav-link logout" href="<%=ctxMenu%>/login?accion=salir"><i class="bi bi-box-arrow-left"></i><span>Cerrar sesión</span></a><div class="sidebar-version">CrediManager • Panel administrativo</div></div></aside>
<main class="main-content"><header class="topbar"><button class="mobile-menu" id="menuToggle" aria-label="Abrir menú"><i class="bi bi-list"></i></button><div class="breadcrumb-text">CrediManager <i class="bi bi-chevron-right"></i><strong><%=Web.esc(request.getAttribute("tituloPagina")==null?"Administración":request.getAttribute("tituloPagina"))%></strong></div><div class="topbar-user"><div class="avatar"><i class="bi bi-person-fill"></i></div><div class="user-meta"><strong><%=Web.esc(usuarioMenu==null?"Usuario":usuarioMenu.getNombreCompleto())%></strong><small><%=Web.esc(rolMenu==null?"":rolMenu.getDescripcion())%></small></div></div></header><section class="page-content">
