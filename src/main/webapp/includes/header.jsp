<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,util.Sesion,util.Web"%>
<%
    String ctx = request.getContextPath();
    String titulo = (String) request.getAttribute("tituloPagina");
    if (titulo == null) {
        titulo = "Administración";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%=Web.esc(titulo)%> | CrediManager</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Plus+Jakarta+Sans:wght@600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link href="<%=ctx%>/assets/css/dashboard.css" rel="stylesheet">
    <link href="<%=ctx%>/assets/css/vistas.css" rel="stylesheet">
</head>
<body>
<div class="app-shell">
    <div class="sidebar-backdrop" id="sidebarBackdrop"></div>
    <aside class="sidebar" id="sidebar">
        <a class="brand" href="<%=ctx%>/tablero">
            <span class="brand-mark"><i class="bi bi-wallet2"></i></span>
            <span>Credi<span class="brand-light">Manager</span></span>
        </a>
        <div class="menu-caption">MENÚ PRINCIPAL</div>
