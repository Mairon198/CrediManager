<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.TipoPrestamo,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Tipos de préstamo");
    List<TipoPrestamo> tipos = (List<TipoPrestamo>) request.getAttribute("tipos");
    String mensaje = (String) session.getAttribute("mensajeTipos");
    if (mensaje != null) session.removeAttribute("mensajeTipos");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">CATÁLOGO DE PRODUCTOS</p>
        <h1>Tipos de préstamo</h1>
        <p class="subtitle">Define tasas anuales, montos mínimos/máximos, plazos y requisitos de garantía.</p>
    </div>
    <a class="btn btn-primary px-3" href="<%=ctx%>/tipos?accion=nuevo">
        <i class="bi bi-plus-lg me-1"></i> Nuevo producto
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
                    <th>Producto crediticio</th>
                    <th class="text-end">Tasa anual</th>
                    <th class="text-end">Monto mínimo</th>
                    <th class="text-end">Monto máximo</th>
                    <th>Plazo permitido</th>
                    <th class="text-end">Mora mensual</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% if (tipos == null || tipos.isEmpty()) { %>
                <tr>
                    <td colspan="8" class="empty-state">
                        <i class="bi bi-tags"></i>
                        <strong>No hay productos crediticios configurados</strong>
                        <span>Registra el primer tipo de préstamo para habilitar solicitudes.</span>
                    </td>
                </tr>
            <% } else { for (TipoPrestamo t : tipos) { %>
                <tr>
                    <td>
                        <div class="entity-meta">
                            <strong>
                                <%=Web.esc(t.getNombre())%>
                                <% if (t.isRequiereGarantia()) { %>
                                    <span class="badge rounded-pill text-bg-light border text-primary ms-1">Exige garantía</span>
                                <% } %>
                            </strong>
                            <small><%=t.getDescripcion() == null ? "Sin descripción" : Web.esc(t.getDescripcion())%></small>
                        </div>
                    </td>
                    <td class="text-end fw-bold text-primary"><%=Formato.porcentaje(t.getTasaInteresAnual())%></td>
                    <td class="text-end"><%=Formato.moneda(t.getMontoMinimo())%></td>
                    <td class="text-end fw-semibold text-dark"><%=Formato.moneda(t.getMontoMaximo())%></td>
                    <td><%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses</td>
                    <td class="text-end"><%=Formato.porcentaje(t.getPorcentajeMora())%></td>
                    <td>
                        <span class="status-pill <%=t.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=t.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                    </td>
                    <td class="text-end text-nowrap">
                        <div class="action-group">
                            <a class="btn btn-sm btn-outline-primary btn-icon" title="Editar condiciones"
                               href="<%=ctx%>/tipos?accion=editar&id=<%=t.getId()%>">
                                <i class="bi bi-pencil"></i>
                            </a>
                            <% if (t.isActivo()) { %>
                            <form class="d-inline" method="post" action="<%=ctx%>/tipos"
                                  onsubmit="return confirm('¿Desactivar este tipo de préstamo?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=t.getId()%>">
                                <button class="btn btn-sm btn-outline-danger btn-icon" title="Desactivar" type="submit">
                                    <i class="bi bi-x-circle"></i>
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
