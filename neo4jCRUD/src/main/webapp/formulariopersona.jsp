<%@page import="com.mycompany.neo4jcrud.modelo.PersonaRequest"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Formulario de persona</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    </head>
    <body>
        <%
            PersonaRequest persona = (PersonaRequest)request.getAttribute("persona");
            String errores = (String)request.getAttribute("errores");
        %>
        <div class="container">

            <h1>Datos de la persona</h1>
            
            <c:if test="${errores != null}">
                <div class="alert alert-danger" role="alert">
                    <%= errores %>
                </div>
            </c:if>

            <form class="row g-3" method="POST" action="PersonasController">
                
                <input type="hidden" id="accion" name="accion" value="guardar">
                
                <div class="col-auto">
                    <label for="codigo" class="form-label">Código</label>
                    <input type="text" class="form-control" id="codigo" name="codigo" readonly
                           value="${persona.id != null ? persona.id : ''}">
                </div>
                <div class="col-12">
                    <label for="nombres" class="form-label">Nombres</label>
                    <input type="text" class="form-control" id="nombres" name="nombres"
                           value="${persona.nombres != null ? persona.nombres : ''}">
                </div>
                <div class="col-12">
                    <label for="apellidos" class="form-label">Apellidos</label>
                    <input type="text" class="form-control" id="apellidos" name="apellidos"
                           value="${persona.apellidos != null ? persona.apellidos : ''}">
                </div>
                <div class="col-md-6">
                    <label for="fechaNac" class="form-label">Fecha de nacimiento</label>
                    <input type="date" class="form-control" id="fechaNac" name="fechaNac"
                           value="${persona.fechaNac != null ? persona.fechaNac : ''}">
                </div>
                <div class="col-md-6">
                    <label for="experiencia" class="form-label">Años de experiencia</label>
                    <input type="number" class="form-control" id="experiencia" name="experiencia"
                           value="${persona.experiencia != null ? persona.experiencia : '0'}">
                </div>
                
                <div class="col-12">
                    <button type="submit" class="btn btn-primary">Guardar</button>
                    <a href="personas" class="btn btn-secondary">
                        <i class="bi bi-arrow-left"></i> Regresar
                    </a>
                </div>
                
            </form>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>