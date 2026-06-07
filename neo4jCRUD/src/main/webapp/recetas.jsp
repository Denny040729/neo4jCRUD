<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.neo4jcrud.modelo.Receta"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Listado de recetas</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body>
<div class="container mt-4">
    <h1>Listado de recetas</h1>

<%
    List<Receta> recetas = (List<Receta>) request.getAttribute("lista_recetas");
    String mensaje = (String) request.getAttribute("mensaje");
    if (mensaje != null) {
%>
    <div class="alert alert-info" role="alert"><%= mensaje %></div>
<%
    }
%>

    <div class="mb-3">
        <a href="recetas?accion=agregar" class="btn btn-primary btn-lg">Crear receta</a>
        <a href="index.html" class="btn btn-secondary btn-lg">Volver al indice</a>
    </div>

    <table class="table">
        <thead class="table-light">
            <tr>
                <th>Nombre</th>
                <th>Tiempo</th>
                <th>Porciones</th>
                <th>Dificultad</th>
                <th>Tipo</th>
                <th>Region</th>
                <th>Ingredientes</th>
                <th>Pasos</th>
                <th>Opciones</th>
            </tr>
        </thead>
        <tbody class="table-group-divider">
<%
    if (recetas != null && !recetas.isEmpty()) {
        for (Receta receta : recetas) {
%>
            <tr>
                <td><%= receta.getNombre_plato() %></td>
                <td><%= receta.getTiempo_preparacion() %> min</td>
                <td><%= receta.getPorciones() %></td>
                <td><%= receta.getDificultad() %></td>
                <td><%= receta.getTipoComida() == null || receta.getTipoComida().isBlank() ? "Sin tipo" : receta.getTipoComida() %></td>
                <td><%= receta.getRegion() == null || receta.getRegion().isBlank() ? "Sin region" : receta.getRegion() %></td>
                <td><%= receta.getIngredientes() == null ? 0 : receta.getIngredientes().size() %></td>
                <td><%= receta.getInstrucciones() == null ? 0 : receta.getInstrucciones().size() %></td>
                <td>
                    <div class="btn-group" role="group">
                        <a href="recetas?accion=editar&codigo=<%= receta.getId() %>" class="btn btn-outline-success btn-sm">
                            <i class="bi bi-pencil"></i> Editar
                        </a>
                        <a href="recetas?accion=eliminar&codigo=<%= receta.getId() %>" class="btn btn-outline-danger btn-sm"
                           onclick="return confirm('Eliminar esta receta?')">
                            <i class="bi bi-trash"></i> Eliminar
                        </a>
                    </div>
                </td>
            </tr>
<%
        }
    } else {
%>
            <tr>
                <td colspan="9" class="text-muted">No hay recetas registradas.</td>
            </tr>
<%
    }
%>
        </tbody>
    </table>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
