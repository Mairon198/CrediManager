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

<div class="split-view">
<div class="panel view-panel">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Producto crediticio</th>
                    <th class="text-end">Tasa anual</th>
                    <th class="text-end">Monto máximo</th>
                    <th>Plazo</th>
                    <th>Estado</th>
                </tr>
            </thead>
            <tbody>
            <% if (tipos == null || tipos.isEmpty()) { %>
                <tr>
                    <td colspan="5" class="empty-state">
                        <i class="bi bi-tags"></i>
                        <strong>No hay productos crediticios configurados</strong>
                        <span>Registra el primer tipo de préstamo para habilitar solicitudes.</span>
                    </td>
                </tr>
            <% } else { for (TipoPrestamo t : tipos) { %>
                <tr data-detalle="tipo-<%=t.getId()%>" tabindex="0">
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
                    <td class="text-end fw-semibold text-dark"><%=Formato.moneda(t.getMontoMaximo())%></td>
                    <td><%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses</td>
                    <td>
                        <span class="status-pill <%=t.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=t.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                    </td>
                    <template id="tipo-<%=t.getId()%>">
                        <div class="detail-head">
                            <div class="detail-icon"><i class="bi bi-tags"></i></div>
                            <div>
                                <h3><%=Web.esc(t.getNombre())%></h3>
                                <span class="status-pill <%=t.isActivo() ? "status-activo" : "status-inactivo"%>"><%=t.isActivo() ? "Activo" : "Inactivo"%></span>
                            </div>
                        </div>
                        <div class="detail-figure">
                            <span>Tasa de interés anual</span>
                            <strong><%=Formato.porcentaje(t.getTasaInteresAnual())%></strong>
                        </div>
                        <% if (t.getDescripcion() != null && !t.getDescripcion().isBlank()) { %>
                        <p class="px-4 pt-3 mb-0 small text-secondary"><%=Web.esc(t.getDescripcion())%></p>
                        <% } %>
                        <div class="detail-section">Condiciones</div>
                        <dl class="detail-list">
                            <div><dt>Monto mínimo</dt><dd><%=Formato.moneda(t.getMontoMinimo())%></dd></div>
                            <div><dt>Monto máximo</dt><dd><%=Formato.moneda(t.getMontoMaximo())%></dd></div>
                            <div><dt>Plazo</dt><dd><%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses</dd></div>
                            <div><dt>Mora mensual</dt><dd><%=Formato.porcentaje(t.getPorcentajeMora())%></dd></div>
                            <div><dt>Exige garantía</dt><dd><%=t.isRequiereGarantia() ? "Sí" : "No"%></dd></div>
                        </dl>
                        <div class="detail-actions">
                            <a class="btn btn-primary" href="<%=ctx%>/tipos?accion=editar&id=<%=t.getId()%>">
                                <i class="bi bi-pencil"></i> Editar condiciones
                            </a>
                            <% if (t.isActivo()) { %>
                            <form method="post" action="<%=ctx%>/tipos"
                                  onsubmit="return confirm('¿Desactivar este tipo de préstamo?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=t.getId()%>">
                                <button class="btn btn-outline-danger" type="submit">
                                    <i class="bi bi-x-circle"></i> Desactivar producto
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
