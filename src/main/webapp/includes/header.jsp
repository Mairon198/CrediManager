<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
String ctx = request.getContextPath();
String paginaActiva = request.getParameter("seccion");
if (paginaActiva == null) paginaActiva = "";
Object usuarioSesion = session.getAttribute("usuario");
String nombreSesion = usuarioSesion == null ? "Usuario" : usuarioSesion.toString();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>CrediManager</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
<link href="<%=ctx%>/assets/css/dashboard.css" rel="stylesheet">
<link href="<%=ctx%>/assets/css/vistas.css" rel="stylesheet">
</head>
<body>
<div class="app-shell">
<aside class="sidebar" id="sidebar">
<a class="brand" href="<%=ctx%>/tablero"><span class="brand-mark"><i class="bi bi-wallet2"></i></span><span>Credi<span class="brand-light">Manager</span></span></a>
<div class="menu-caption">MENÚ PRINCIPAL</div>
