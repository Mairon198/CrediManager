<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Usuario,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Mi perfil");
    Usuario u = (Usuario) request.getAttribute("perfil");
    String ok = (String) session.getAttribute("mensajePerfil");
    if (ok != null) session.removeAttribute("mensajePerfil");
    String ini = "U";
    if (u != null && u.getNombreCompleto() != null && !u.getNombreCompleto().isBlank()) {
        String[] partes = u.getNombreCompleto().trim().split("\\s+");
        ini = partes.length > 1
                ? ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase()
                : ("" + partes[0].charAt(0)).toUpperCase();
    }
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">CONFIGURACIÓN PERSONAL</p>
        <h1>Mi perfil de usuario</h1>
        <p class="subtitle">Revisa la información de tu credencial activa y actualiza tu contraseña de acceso.</p>
    </div>
</div>

<% if (ok != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(ok)%></span>
    </div>
<% } %>
<% if (request.getAttribute("error") != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(request.getAttribute("error"))%></span>
    </div>
<% } %>

<div class="row g-4">
    <div class="col-lg-5">
        <div class="panel h-100">
            <div class="d-flex align-items-center gap-3 mb-4">
                <div class="avatar avatar-lg"><%=Web.esc(ini)%></div>
                <div>
                    <h5 class="fw-bold mb-1 text-dark"><%=Web.esc(u.getNombreCompleto())%></h5>
                    <span class="status-pill status-solicitado"><%=Web.esc(u.getRol().getDescripcion())%></span>
                </div>
            </div>

            <div class="d-grid gap-2">
                <div class="detail-item">
                    <span>Identificador de sesión</span>
                    <strong>@<%=Web.esc(u.getNombreUsuario())%></strong>
                </div>
                <div class="detail-item">
                    <span>Código de rol</span>
                    <strong><%=Web.esc(u.getRol().name())%></strong>
                </div>
                <div class="detail-item">
                    <span>Último inicio de sesión</span>
                    <strong><%=u.getUltimoAcceso() == null ? "Sesión actual" : Formato.fechaHora(u.getUltimoAcceso())%></strong>
                </div>
                <div class="detail-item">
                    <span>Estado de la cuenta</span>
                    <strong><span class="status-pill status-activo">Activa y verificada</span></strong>
                </div>
            </div>
        </div>
    </div>

    <div class="col-lg-7">
        <div class="panel h-100">
            <div class="panel-heading mb-3">
                <div>
                    <h2>Actualizar contraseña</h2>
                    <p>Tu clave se almacena protegida mediante huella criptográfica PBKDF2-SHA256</p>
                </div>
                <span class="heading-icon"><i class="bi bi-shield-lock"></i></span>
            </div>

            <form method="post" action="<%=request.getContextPath()%>/perfil" id="formClave" class="row g-3">
                <div class="col-12">
                    <label class="form-label">Contraseña actual *</label>
                    <input type="password" name="contrasenaActual" class="form-control" required autocomplete="current-password">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Nueva contraseña *</label>
                    <input type="password" name="nuevaContrasena" id="nueva" class="form-control" minlength="8" required autocomplete="new-password">
                    <div class="form-text">Debe contener al menos 8 caracteres.</div>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Confirmar nueva contraseña *</label>
                    <input type="password" name="confirmarContrasena" id="confirmar" class="form-control" minlength="8" required autocomplete="new-password">
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary px-4" type="submit">
                        <i class="bi bi-key-fill me-1"></i> Guardar nueva contraseña
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    document.getElementById('formClave').addEventListener('submit', function (e) {
        if (document.getElementById('nueva').value !== document.getElementById('confirmar').value) {
            e.preventDefault();
            alert('La confirmación de la nueva contraseña no coincide.');
        }
    });
</script>
<jsp:include page="/includes/footer.jsp"/>
