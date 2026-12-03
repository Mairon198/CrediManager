<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Usuario,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Usuarios");
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
    String mensaje = (String) session.getAttribute("mensajeUsuarios");
    if (mensaje != null) session.removeAttribute("mensajeUsuarios");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">SEGURIDAD Y ACCESOS</p>
        <h1>Usuarios del sistema</h1>
        <p class="subtitle">Gestiona operadores, roles de acceso y desbloqueo de credenciales.</p>
    </div>
    <a class="btn btn-primary px-3" href="<%=ctx%>/usuarios?accion=nuevo">
        <i class="bi bi-person-plus-fill me-1"></i> Nuevo usuario
    </a>
</div>

<% if (mensaje != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(mensaje)%></span>
    </div>
<% } %>

<div class="split-view">
<div class="panel view-panel">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Operador</th>
                    <th>Rol asignado</th>
                    <th>Último acceso</th>
                    <th>Estado</th>
                </tr>
            </thead>
            <tbody>
            <% if (usuarios == null || usuarios.isEmpty()) { %>
                <tr>
                    <td colspan="4" class="empty-state">
                        <i class="bi bi-person-gear"></i>
                        <strong>No hay usuarios registrados</strong>
                        <span>Crea el primer usuario administrativo.</span>
                    </td>
                </tr>
            <% } else {
                for (Usuario u : usuarios) {
                    String ini = u.getNombreCompleto() != null && !u.getNombreCompleto().isBlank()
                            ? ("" + u.getNombreCompleto().trim().charAt(0)).toUpperCase() : "U";
                    boolean bloqueado = u.estaBloqueado(5);
            %>
                <tr data-detalle="usuario-<%=u.getId()%>" tabindex="0">
                    <td>
                        <div class="entity-cell">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div class="entity-meta">
                                <strong><%=Web.esc(u.getNombreCompleto())%></strong>
                                <small>@<%=Web.esc(u.getNombreUsuario())%></small>
                            </div>
                        </div>
                    </td>
                    <td>
                        <span class="status-pill <%=u.esAdmin() ? "status-aprobado" : "status-solicitado"%>">
                            <%=u.getRol().getDescripcion()%>
                        </span>
                    </td>
                    <td><%=u.getUltimoAcceso() == null ? "Nunca" : Formato.fechaHora(u.getUltimoAcceso())%></td>
                    <td>
                        <span class="status-pill <%=u.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=u.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                        <% if (bloqueado) { %>
                            <span class="status-pill status-en_mora ms-1">Bloqueado</span>
                        <% } %>
                    </td>
                    <template id="usuario-<%=u.getId()%>">
                        <div class="detail-head">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div>
                                <h3><%=Web.esc(u.getNombreCompleto())%></h3>
                                <small>@<%=Web.esc(u.getNombreUsuario())%></small>
                            </div>
                        </div>
                        <div class="detail-section">Cuenta</div>
                        <dl class="detail-list">
                            <div><dt>Rol</dt><dd><%=u.getRol().getDescripcion()%></dd></div>
                            <div><dt>Estado</dt><dd><%=u.isActivo() ? "Activo" : "Inactivo"%></dd></div>
                            <div><dt>Último acceso</dt><dd><%=u.getUltimoAcceso() == null ? "Nunca" : Formato.fechaHora(u.getUltimoAcceso())%></dd></div>
                            <div><dt>Intentos fallidos</dt><dd class="<%=bloqueado ? "text-danger" : ""%>"><%=u.getIntentosFallidos()%> de 5<%=bloqueado ? " · bloqueado" : ""%></dd></div>
                            <div><dt>Creado</dt><dd><%=u.getFechaCreacion() == null ? "—" : Formato.fechaHora(u.getFechaCreacion())%></dd></div>
                        </dl>
                        <div class="detail-actions">
                            <a class="btn btn-primary" href="<%=ctx%>/usuarios?accion=editar&id=<%=u.getId()%>">
                                <i class="bi bi-pencil"></i> Editar usuario
                            </a>
                            <% if (u.getIntentosFallidos() > 0) { %>
                            <form method="post" action="<%=ctx%>/usuarios">
                                <input type="hidden" name="accion" value="desbloquear">
                                <input type="hidden" name="id" value="<%=u.getId()%>">
                                <button class="btn btn-outline-warning" type="submit">
                                    <i class="bi bi-unlock"></i> Reiniciar intentos y desbloquear
                                </button>
                            </form>
                            <% } %>
                            <% if (u.isActivo()) { %>
                            <form method="post" action="<%=ctx%>/usuarios"
                                  onsubmit="return confirm('¿Desactivar esta cuenta de usuario?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=u.getId()%>">
                                <button class="btn btn-outline-danger" type="submit">
                                    <i class="bi bi-person-x"></i> Desactivar cuenta
                                </button>
                            </form>
                            <% } %>
                        </div>
                    </template>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/includes/panel-detalle.jsp" %>
</div>
<jsp:include page="/includes/footer.jsp"/>
