<%-- 
    Document   : relaciones
    Created on : 11 may. 2026, 10:41:29
    Author     : ovida
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Gestionar Relaciones - ${personaOrigen.nombres} ${personaOrigen.apellidos}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    </head>
    <body>
        <div class="container mt-4">
            
            <c:if test="${mensaje != null}">
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <i class="bi bi-check-circle"></i> ${mensaje}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>
            
            <c:if test="${error != null}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="bi bi-exclamation-triangle"></i> ${error}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>
            
            <div class="card mb-4">
                <div class="card-header bg-primary text-white">
                    <h3 class="mb-0">
                        <i class="bi bi-share"></i> Gestionar Relaciones
                    </h3>
                </div>
                <div class="card-body">
                    <h4>Persona: <strong>${personaOrigen.nombres} ${personaOrigen.apellidos}</strong></h4>
                    <p class="text-muted">ID: ${personaOrigen.id}</p>
                </div>
            </div>
            
            <div class="row">
                <div class="col-md-5 mb-4">
                    <div class="card h-100">
                        <div class="card-header bg-success text-white">
                            <h5 class="mb-0"><i class="bi bi-plus-circle"></i> Nueva Relación</h5>
                        </div>
                        <div class="card-body">
                            <form method="POST" action="relaciones">
                                <input type="hidden" name="accion" value="guardar">
                                <input type="hidden" name="personaOrigenId" value="${personaOrigen.id}">
                                
                                <div class="mb-3">
                                    <label for="personaDestinoId" class="form-label">Seleccionar persona para relacionar:</label>
                                    <select class="form-select" id="personaDestinoId" name="personaDestinoId" required>
                                        <option value="">-- Seleccione una persona --</option>
                                        <c:forEach var="persona" items="${todasPersonas}">
                                            <option value="${persona.id}">
                                                ${persona.nombres} ${persona.apellidos}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                
                                <div class="mb-3">
                                    <label for="tipoRelacion" class="form-label">Tipo de relación:</label>
                                    <select class="form-select" id="tipoRelacion" name="tipoRelacion">
                                        <option value="CONOCE">CONOCE</option>
                                        <option value="AMIGO_DE">AMIGO_DE</option>
                                        <option value="TRABAJA_CON">TRABAJA_CON</option>
                                        <option value="FAMILIA_DE">FAMILIA_DE</option>
                                    </select>
                                </div>
                                
                                <button type="submit" class="btn btn-success w-100">
                                    <i class="bi bi-link"></i> Crear Relación
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
                
                <div class="col-md-7 mb-4">
                    <div class="card h-100">
                        <div class="card-header bg-info text-white">
                            <h5 class="mb-0"><i class="bi bi-diagram-3"></i> Relaciones Existentes</h5>
                        </div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${empty relacionesExistentes}">
                                    <div class="alert alert-info">
                                        <i class="bi bi-info-circle"></i> Esta persona aún no tiene relaciones registradas.
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="table-responsive">
                                        <table class="table table-hover">
                                            <thead class="table-light">
                                                <tr>
                                                    <th>Persona relacionada</th>
                                                    <th>Tipo de relación</th>
                                                    <th>Fecha</th>
                                                    <th>Acciones</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="relacion" items="${relacionesExistentes}">
                                                    <tr>
                                                        <td>
                                                            <strong>${relacion.nombres} ${relacion.apellidos}</strong>
                                                            <br>
                                                            <small class="text-muted">ID: ${relacion.id}</small>
                                                        </td>
                                                        <td>
                                                            <span class="badge bg-secondary">${relacion.tipoRelacion}</span>
                                                        </td>
                                                        <td>
                                                            <small>${relacion.fechaRelacion}</small>
                                                        </td>
                                                        <td>
                                                            <a href="relaciones?accion=eliminar&origenId=${personaOrigen.id}&destinoId=${relacion.id}&tipoRelacion=${relacion.tipoRelacion}" 
                                                               class="btn btn-sm btn-danger"
                                                               onclick="return confirm('¿Eliminar esta relación?')">
                                                                <i class="bi bi-trash"></i> Eliminar
                                                            </a>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
            
            <div class="mt-3">
                <a href="personas" class="btn btn-secondary">
                    <i class="bi bi-arrow-left"></i> Volver al Listado
                </a>
            </div>
        </div>
        
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>