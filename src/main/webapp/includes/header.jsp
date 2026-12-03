<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,util.Sesion,util.Web"%>
<%
    String ctx = request.getContextPath();
    String titulo = (String) request.getAttribute("tituloPagina");
    if (titulo == null) {
        titulo = "Administración";
    }
    // Versión de los estilos: cambia cada vez que se modifica el CSS, así el navegador no usa una copia vieja.
    long versionCss = 0;
    for (String css : new String[]{"/assets/css/dashboard.css", "/assets/css/vistas.css"}) {
        String ruta = application.getRealPath(css);
        if (ruta != null) {
            versionCss = Math.max(versionCss, new java.io.File(ruta).lastModified());
        }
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
    <link href="<%=ctx%>/assets/css/dashboard.css?v=<%=versionCss%>" rel="stylesheet">
    <link href="<%=ctx%>/assets/css/vistas.css?v=<%=versionCss%>" rel="stylesheet">
</head>
<body>
<div class="app-shell">
    <header class="topnav">
        <div class="topnav-inner">
            <a class="brand" href="<%=ctx%>/tablero">
                <span class="brand-mark"><i class="bi bi-wallet2"></i></span>
                <span>Credi<span class="brand-light">Manager</span></span>
            </a>
