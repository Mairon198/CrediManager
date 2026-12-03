<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>500 Error interno | CrediManager</title>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
</head>
<body style="background:#f3f6fc;font-family:'Plus Jakarta Sans',system-ui,sans-serif">
<main class="container min-vh-100 d-flex align-items-center justify-content-center p-3">
    <div class="bg-white border rounded-4 shadow-sm p-4 p-md-5 text-center" style="max-width:490px;border-color:#e4eaf3!important">
        <div class="mx-auto mb-3 d-grid" style="width:68px;height:68px;place-items:center;border-radius:18px;background:#fef2f2;color:#dc2626;font-size:30px">
            <i class="bi bi-hdd-network"></i>
        </div>
        <span class="badge rounded-pill text-bg-danger mb-2 px-3 py-1">Error 500</span>
        <h1 class="h3 fw-bold text-dark mb-2">Ocurrió un error inesperado</h1>
        <p class="text-secondary mb-4" style="font-size:14px">
            No fue posible completar la solicitud en este momento. Verifica la conexión con la base de datos o intenta nuevamente.
        </p>
        <a class="btn btn-primary px-4 rounded-3 fw-semibold" href="<%=request.getContextPath()%>/tablero">
            <i class="bi bi-house-door me-1"></i> Regresar al inicio
        </a>
    </div>
</main>
</body>
</html>
