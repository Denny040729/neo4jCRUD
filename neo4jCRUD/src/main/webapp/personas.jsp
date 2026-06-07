<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Listado de personas</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    </head>
    <body>
        <%
            String mensaje = (String) request.getAttribute("mensaje");
        %>

        <div class="container">

            <h1>Listado de personas</h1>

            <c:if test="${mensaje != null}">
                <div class="alert alert-danger" role="alert">
                    <%= mensaje%>
                </div>
            </c:if>

            <form action="PersonasController">

                <input type="hidden" id="accion" name="accion" value="agregar">

                <div class="mb-3">

                    <table class="table">
                        <thead class="table-light">
                            <tr>
                                <th scope="col" style="width: 1%; white-space: nowrap;">Código</th>
                                <th scope="col">Nombres</th>
                                <th scope="col">Apellidos</th>
                                <th scope="col">Fecha nacimiento</th>
                                <th scope="col">Experiencia</th>
                                <th scope="col">Opciones</th>
                            </tr>
                        </thead>
                        <tbody class="table-group-divider">
                            <c:forEach var="persona" items="${lista_personas}">
                                <tr style="width: 1%;">
                                    <th scope="row">${persona.id}</th>
                                    <td>${persona.nombres}</td>
                                    <td>${persona.apellidos}</td>
                                    <td>${persona.fechaNac}</td>
                                    <td>${persona.experiencia}</td>
                                    <td>
                                        <div class="btn-group" role="group">
                                            <a href="PersonasController?accion=editar&codigo=${persona.id}" class="btn btn-outline-success btn-sm">
                                                <i class="bi bi-pencil"></i> Editar
                                            </a>
                                            <a href="relaciones?accion=crear&personaId=${persona.id}" class="btn btn-outline-info btn-sm">
                                                <i class="bi bi-share"></i> Relación
                                            </a>
                                            <a href="PersonasController?accion=eliminar&codigo=${persona.id}" class="btn btn-outline-danger btn-sm"
                                               onclick="return confirm('¿Eliminar a ${persona.nombres} ${persona.apellidos}?')">
                                                <i class="bi bi-trash"></i> Eliminar
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="col-12">
                    <button type="submit" class="btn btn-primary btn-lg">Crear persona</button>
                    <a href="index.html" class="btn btn-secondary btn-lg">Volver al índice</a>
                </div>

            </form>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>