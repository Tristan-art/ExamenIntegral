<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supervisión de Pedidos - ISIL</title>
    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
</head>
<body>
<div class="contenedor">
    <header class="cabecera">
        <div>
            <p class="eyebrow">Spring MVC · API Gateway · Revisión Distribuida</p>
            <h1>Supervisión de pedidos</h1>
            <p class="subtitulo">
                Consulta el estado de revisión y registra observaciones vía Gateway sin exponer detalles técnicos.
            </p>
        </div>

        <div class="acciones-cabecera">
            <c:url var="pedidosUrl" value="/pedidos"/>
            <a href="${pedidosUrl}" class="boton-link boton-link-secundario">
                <span aria-hidden="true">←</span>
                Volver a pedidos
            </a>

            <c:url var="reportesUrl" value="/reportes/pedidos"/>
            <a href="${reportesUrl}" class="boton-link boton-link-secundario">
                Ver reportes
            </a>

            <c:url var="logoutUrl" value="/logout"/>
            <form method="post" action="${logoutUrl}">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit">Cerrar sesión</button>
            </form>
        </div>
    </header>

    <section class="tarjeta">
        <c:if test="${not empty error}">
            <div class="alerta error">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <c:if test="${not empty exito}">
            <div class="alerta exito">
                <c:out value="${exito}"/>
            </div>
        </c:if>

        <h2>Resumen de revisión</h2>
        <c:choose>
            <c:when test="${not empty estadisticas}">
                <div class="tabla-scroll">
                    <table>
                        <thead>
                        <tr>
                            <th>Total pedidos</th>
                            <th>Revisados</th>
                            <th>Pendientes</th>
                            <th>% Revisado</th>
                        </tr>
                        </thead>
                        <tbody>
                        <tr>
                            <td><c:out value="${estadisticas.totalPedidos}"/></td>
                            <td><c:out value="${estadisticas.totalRevisados}"/></td>
                            <td><c:out value="${estadisticas.totalPendientes}"/></td>
                            <td>
                                <fmt:formatNumber value="${estadisticas.porcentajeRevisado}"
                                                  minFractionDigits="2" maxFractionDigits="2"/>%
                            </td>
                        </tr>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <p class="subtitulo">Resumen no disponible en este momento.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="tarjeta">
        <h2>Filtrar por estado</h2>
        <c:url var="supervisionUrl" value="/supervision/pedidos"/>
        <form method="get" action="${supervisionUrl}" class="form-grid">
            <label>
                Estado
                <select name="estado">
                    <option value="" ${empty estado ? 'selected' : ''}>Todos</option>
                    <option value="PENDIENTE" ${estado eq 'PENDIENTE' ? 'selected' : ''}>PENDIENTE</option>
                    <option value="REVISADO" ${estado eq 'REVISADO' ? 'selected' : ''}>REVISADO</option>
                </select>
            </label>
            <button type="submit">Filtrar</button>
        </form>
    </section>

    <section class="tarjeta">
        <h2>Pedidos en supervisión</h2>
        <div class="tabla-scroll">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Observación</th>
                    <th>Fecha revisión</th>
                    <th>Acción</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${revisiones}">
                    <tr>
                        <td><c:out value="${item.pedidoId}"/></td>
                        <td><c:out value="${item.cliente}"/></td>
                        <td><c:out value="${item.productoCodigo}"/></td>
                        <td>
                            S/ <fmt:formatNumber value="${item.total}"
                                                 minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td>
                            <c:out value="${item.revisado ? 'REVISADO' : 'PENDIENTE'}"/>
                        </td>
                        <td>
                            <c:out value="${empty item.observacion ? '-' : item.observacion}"/>
                        </td>
                        <td>
                            <c:out value="${empty item.fechaRevision ? '-' : item.fechaRevision}"/>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not item.revisado}">
                                    <c:url var="revisarUrl" value="/supervision/pedidos/${item.pedidoId}/revisar"/>
                                    <form method="post" action="${revisarUrl}">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <input type="hidden" name="estado" value="${fn:escapeXml(estado)}">
                                        <input type="text"
                                               name="observacion"
                                               maxlength="500"
                                               placeholder="Ej. Conforme"
                                               required>
                                        <button type="submit">Revisar</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <span>Revisado</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty revisiones}">
                    <tr>
                        <td colspan="8" class="sin-datos">No hay pedidos para mostrar con el filtro actual.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>
