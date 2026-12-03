<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="util.Web"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>403 Acceso denegado | CrediManager</title>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body style="background:#f3f6fc;font-family:'Plus Jakarta Sans',system-ui,sans-serif">
<main class="container min-vh-100 d-flex align-items-center justify-content-center p-3">
    <div class="bg-white border rounded-4 shadow-sm p-4 p-md-5 text-center" style="max-width:490px;border-color:#e4eaf3!important">
        <div class="mx-auto mb-3 d-grid" style="width:68px;height:68px;place-items:center;border-radius:18px;background:#fffbeb;color:#d97706;font-size:30px">
            <i class="bi bi-shield-exclamation"></i>
        </div>
        <span class="badge rounded-pill text-bg-warning mb-2 px-3 py-1">Código 403</span>
        <h1 class="h3 fw-bold text-dark mb-2">Acceso restringido</h1>
        <p class="text-secondary mb-4" style="font-size:14px">
            <%=request.getAttribute("mensajeError") != null
                    ? Web.esc(request.getAttribute("mensajeError"))
                    : "Tu rol actual no cuenta con permisos para ingresar a este módulo del sistema."%>
        </p>
        <div class="d-flex gap-2 justify-content-center flex-wrap">
            <a class="btn btn-primary px-4 rounded-3 fw-semibold" href="<%=request.getContextPath()%>/tablero">
                <i class="bi bi-grid-1x2 me-1"></i> Ir al Dashboard
            </a>
            <a class="btn btn-outline-secondary px-3 rounded-3 fw-semibold" href="<%=request.getContextPath()%>/login?accion=salir">
                <i class="bi bi-box-arrow-right me-1"></i> Cambiar usuario
            </a>
        </div>
    </div>
</main>
</body>
</html>
