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

<div class="panel view-panel">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Operador</th>
                    <th>Usuario</th>
                    <th>Rol asignado</th>
                    <th>Último acceso</th>
                    <th>Intentos fallidos</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% if (usuarios == null || usuarios.isEmpty()) { %>
                <tr>
                    <td colspan="7" class="empty-state">
                        <i class="bi bi-person-gear"></i>
                        <strong>No hay usuarios registrados</strong>
                        <span>Crea el primer usuario administrativo.</span>
                    </td>
                </tr>
            <% } else {
                for (Usuario u : usuarios) {
                    String ini = u.getNombreCompleto() != null && !u.getNombreCompleto().isBlank()
                            ? ("" + u.getNombreCompleto().trim().charAt(0)).toUpperCase() : "U";
            %>
                <tr>
                    <td>
                        <div class="entity-cell">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div class="entity-meta">
                                <strong><%=Web.esc(u.getNombreCompleto())%></strong>
                            </div>
                        </div>
                    </td>
                    <td><span class="code-chip">@<%=Web.esc(u.getNombreUsuario())%></span></td>
                    <td>
                        <span class="status-pill <%=u.esAdmin() ? "status-aprobado" : "status-solicitado"%>">
                            <%=u.getRol().getDescripcion()%>
                        </span>
                    </td>
                    <td><%=u.getUltimoAcceso() == null ? "Nunca" : Formato.fechaHora(u.getUltimoAcceso())%></td>
                    <td>
                        <span class="fw-semibold"><%=u.getIntentosFallidos()%> / 5</span>
                        <% if (u.estaBloqueado(5)) { %>
                            <span class="status-pill status-en_mora ms-1">Bloqueado</span>
                        <% } %>
                    </td>
                    <td>
                        <span class="status-pill <%=u.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=u.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                    </td>
                    <td class="text-end text-nowrap">
                        <div class="action-group">
                            <a class="btn btn-sm btn-outline-primary btn-icon" title="Editar usuario"
                               href="<%=ctx%>/usuarios?accion=editar&id=<%=u.getId()%>">
                                <i class="bi bi-pencil"></i>
                            </a>
                            <% if (u.getIntentosFallidos() > 0) { %>
                            <form class="d-inline" method="post" action="<%=ctx%>/usuarios">
                                <input type="hidden" name="accion" value="desbloquear">
                                <input type="hidden" name="id" value="<%=u.getId()%>">
                                <button class="btn btn-sm btn-outline-warning btn-icon" title="Reiniciar intentos / Desbloquear" type="submit">
                                    <i class="bi bi-unlock"></i>
                                </button>
                            </form>
                            <% } %>
                            <% if (u.isActivo()) { %>
                            <form class="d-inline" method="post" action="<%=ctx%>/usuarios"
                                  onsubmit="return confirm('¿Desactivar esta cuenta de usuario?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=u.getId()%>">
                                <button class="btn btn-sm btn-outline-danger btn-icon" title="Desactivar" type="submit">
                                    <i class="bi bi-person-x"></i>
                                </button>
                            </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<jsp:include page="/includes/footer.jsp"/>
