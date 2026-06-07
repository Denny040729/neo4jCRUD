package com.mycompany.neo4jcrud.controlador;

import com.mycompany.neo4jcrud.bean.neo4jBean;
import com.mycompany.neo4jcrud.modelo.Persona;
import com.mycompany.neo4jcrud.modelo.PersonaRequest;
import com.mycompany.neo4jcrud.persistencia.PersonaDB;
import jakarta.inject.Inject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "PersonasController", urlPatterns = {"/personas", "/PersonasController"})
public class PersonasController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(PersonasController.class);

    @Inject
    private neo4jBean neo4jBean;

    private PersonaDB personaDB;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (neo4jBean == null) {
            neo4jBean = new neo4jBean();
        }
        personaDB = new PersonaDB(neo4jBean.getDriver());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        logger.info("Acción recibida: {}", accion);

        switch (accion) {
            case "agregar":
                crearPersona(request, response);
                break;
            case "guardar":
                guardarPersona(request, response);
                break;
            case "editar":
                editarPersona(request, response);
                break;
            case "eliminar":
                eliminarPersona(request, response);
                break;
            case "listar":
            default:
                listarPersonas(request, response);
                break;
        }
    }

    private void listarPersonas(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Persona> lista = personaDB.getPersonas();
            request.setAttribute("lista_personas", lista);
        } catch (Exception e) {
            logger.error("Error listando personas", e);
            request.setAttribute("mensaje", "Error al recuperar la lista: " + e.getMessage());
        }
        request.getRequestDispatcher("/personas.jsp").forward(request, response);
    }
 
    private void crearPersona(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("persona", new PersonaRequest());
        request.setAttribute("errores", null);
        request.getRequestDispatcher("/formulariopersona.jsp").forward(request, response);
    }

    private void editarPersona(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        try {
            Persona persona = personaDB.buscar(codigo);
            if (persona == null) {
                request.setAttribute("mensaje", "Persona no encontrada");
                listarPersonas(request, response);
                return;
            }
            PersonaRequest personaReq = new PersonaRequest(
                persona.getId(),
                persona.getNombres(),
                persona.getApellidos(),
                persona.getFechaNac().toString(),
                String.valueOf(persona.getExperiencia())
            );
            request.setAttribute("persona", personaReq);
            request.setAttribute("errores", null);
            request.getRequestDispatcher("/formulariopersona.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error al buscar persona para editar", e);
            request.setAttribute("mensaje", "Error al recuperar datos");
            listarPersonas(request, response);
        }
    }

    private void guardarPersona(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        String nombres = request.getParameter("nombres");
        String apellidos = request.getParameter("apellidos");
        String fechaNac = request.getParameter("fechaNac");
        String experiencia = request.getParameter("experiencia");

        String errores = personaDB.validar(nombres, apellidos, fechaNac, experiencia);
        if (!errores.isEmpty()) {
            PersonaRequest pr = new PersonaRequest(codigo, nombres, apellidos, fechaNac, experiencia);
            request.setAttribute("persona", pr);
            request.setAttribute("errores", errores);
            request.getRequestDispatcher("/formulariopersona.jsp").forward(request, response);
            return;
        }

        boolean ok;
        try {
            if (codigo == null || codigo.isEmpty()) {
                ok = personaDB.insertar(nombres, apellidos, fechaNac, experiencia);
            } else {
                ok = personaDB.editar(codigo, nombres, apellidos, fechaNac, experiencia);
            }
            if (ok) {
                request.setAttribute("mensaje", "Guardado correctamente");
            } else {
                request.setAttribute("mensaje", "Error al guardar");
            }
        } catch (Exception e) {
            logger.error("Error guardando persona", e);
            request.setAttribute("mensaje", "Excepción: " + e.getMessage());
        }
        listarPersonas(request, response);
    }

    private void eliminarPersona(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        try {
            boolean ok = personaDB.eliminar(codigo);
            if (ok) {
                request.setAttribute("mensaje", "Eliminado correctamente");
            } else {
                request.setAttribute("mensaje", "Error al eliminar");
            }
        } catch (Exception e) {
            logger.error("Error eliminando persona", e);
            request.setAttribute("mensaje", "Excepción: " + e.getMessage());
        }
        listarPersonas(request, response);
    }
}