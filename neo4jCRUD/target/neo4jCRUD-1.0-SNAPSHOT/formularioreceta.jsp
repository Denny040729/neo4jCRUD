<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.mycompany.neo4jcrud.modelo.Ingrediente"%>
<%@page import="com.mycompany.neo4jcrud.modelo.RecetaRequest"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Formulario de receta</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body>
<%
    RecetaRequest receta = (RecetaRequest) request.getAttribute("receta");
    String errores = (String) request.getAttribute("errores");
    if (receta == null) {
        receta = new RecetaRequest();
    }
    List<Ingrediente> ingredientes = receta.getIngredientes();
    List<String> instrucciones = receta.getInstrucciones();
%>
<div class="container mt-4">
    <h1>Datos de la receta</h1>

<%
    if (errores != null) {
%>
    <div class="alert alert-danger" role="alert"><%= errores %></div>
<%
    }
%>

    <form class="row g-3" method="POST" action="recetas">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="codigo" value="<%= receta.getId() %>">

        <div class="col-12">
            <label class="form-label">Nombre del plato</label>
            <input type="text" name="nombre_plato" class="form-control" value="<%= receta.getNombre_plato() %>">
        </div>

        <div class="col-md-4">
            <label class="form-label">Tiempo de preparacion</label>
            <input type="number" name="tiempo_preparacion" class="form-control" value="<%= receta.getTiempo_preparacion() %>">
        </div>

        <div class="col-md-4">
            <label class="form-label">Porciones</label>
            <input type="number" name="porciones" class="form-control" value="<%= receta.getPorciones() %>">
        </div>

        <div class="col-md-4">
            <label class="form-label">Dificultad</label>
            <input type="text" name="dificultad" class="form-control" value="<%= receta.getDificultad() %>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Tipo de comida</label>
            <input type="text" name="tipoComida" class="form-control"
                   placeholder="Ej. Mexicana, Postre, Desayuno"
                   value="<%= receta.getTipoComida() %>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Region</label>
            <input type="text" name="region" class="form-control"
                   placeholder="Ej. Oaxaca, Yucatan, Mediterranea"
                   value="<%= receta.getRegion() %>">
        </div>

        <div class="col-12">
            <hr>
            <h5>Ingredientes</h5>
            <div id="ingredientes">
<%
    if (ingredientes != null && !ingredientes.isEmpty()) {
        for (Ingrediente ingrediente : ingredientes) {
%>
                <div class="row mb-2">
                    <div class="col">
                        <input type="text" name="nombre[]" class="form-control" placeholder="Ingrediente" value="<%= ingrediente.getNombre() %>">
                    </div>
                    <div class="col">
                        <input type="number" name="cantidad[]" class="form-control" placeholder="Cantidad" value="<%= ingrediente.getCantidad() %>">
                    </div>
                    <div class="col">
                        <input type="text" name="unidad[]" class="form-control" placeholder="Unidad" value="<%= ingrediente.getUnidad() %>">
                    </div>
                </div>
<%
        }
    } else {
%>
                <div class="row mb-2">
                    <div class="col">
                        <input type="text" name="nombre[]" class="form-control" placeholder="Ingrediente">
                    </div>
                    <div class="col">
                        <input type="number" name="cantidad[]" class="form-control" placeholder="Cantidad">
                    </div>
                    <div class="col">
                        <input type="text" name="unidad[]" class="form-control" placeholder="Unidad">
                    </div>
                </div>
<%
    }
%>
            </div>
            <button type="button" class="btn btn-outline-secondary" onclick="agregarIngrediente()">Agregar ingrediente</button>
        </div>

        <div class="col-12">
            <hr>
            <h5>Instrucciones</h5>
            <div id="instrucciones">
<%
    if (instrucciones != null && !instrucciones.isEmpty()) {
        for (String instruccion : instrucciones) {
%>
                <div class="mb-2">
                    <input type="text" name="instruccion[]" class="form-control" placeholder="Paso" value="<%= instruccion %>">
                </div>
<%
        }
    } else {
%>
                <div class="mb-2">
                    <input type="text" name="instruccion[]" class="form-control" placeholder="Paso 1">
                </div>
<%
    }
%>
            </div>
            <button type="button" class="btn btn-outline-secondary" onclick="agregarPaso()">Agregar paso</button>
        </div>

        <div class="col-12">
            <button type="submit" class="btn btn-primary">Guardar</button>
            <a href="recetas" class="btn btn-secondary"><i class="bi bi-arrow-left"></i> Regresar</a>
        </div>
    </form>
</div>

<script>
function agregarIngrediente() {
    const div = document.createElement("div");
    div.classList.add("row", "mb-2");
    div.innerHTML = `
        <div class="col">
            <input type="text" name="nombre[]" class="form-control" placeholder="Ingrediente">
        </div>
        <div class="col">
            <input type="number" name="cantidad[]" class="form-control" placeholder="Cantidad">
        </div>
        <div class="col">
            <input type="text" name="unidad[]" class="form-control" placeholder="Unidad">
        </div>`;
    document.getElementById("ingredientes").appendChild(div);
}

function agregarPaso() {
    const div = document.createElement("div");
    div.classList.add("mb-2");
    div.innerHTML = `<input type="text" name="instruccion[]" class="form-control" placeholder="Paso">`;
    document.getElementById("instrucciones").appendChild(div);
}
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
