package com.mycompany.neo4jcrud.controlador;

import com.mycompany.neo4jcrud.bean.neo4jBean;
import com.mycompany.neo4jcrud.modelo.Persona;
import com.mycompany.neo4jcrud.modelo.RelacionRequest;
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
import java.util.Map;

@WebServlet(name = "RelacionesController", urlPatterns = {"/relaciones"})
public class RelacionesController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RelacionesController.class);
    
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
        if (accion == null) accion = "crear";
        
        switch (accion) {
            case "crear":
                mostrarFormularioRelacion(request, response);
                break;
            case "guardar":
                guardarRelacion(request, response);
                break;
            case "eliminar":
                eliminarRelacion(request, response);
                break;
            default:
                response.sendRedirect("personas");
                break;
        }
    }
    
    private void mostrarFormularioRelacion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String personaId = request.getParameter("personaId");
        
        try {
            Persona personaOrigen = personaDB.buscar(personaId);
            if (personaOrigen == null) {
                request.setAttribute("mensaje", "Persona no encontrada");
                response.sendRedirect("personas");
                return;
            }
            
            List<Persona> todasPersonas = personaDB.getTodasPersonas();
            todasPersonas.removeIf(p -> p.getId().equals(personaId));
            
            List<Map<String, Object>> relacionesExistentes = personaDB.getRelacionesDePersona(personaId);
            
            request.setAttribute("personaOrigen", personaOrigen);
            request.setAttribute("todasPersonas", todasPersonas);
            request.setAttribute("relacionesExistentes", relacionesExistentes);
            request.setAttribute("relacionRequest", new RelacionRequest());
            
        } catch (Exception e) {
            logger.error("Error preparando formulario de relación", e);
            request.setAttribute("error", "Error al cargar datos: " + e.getMessage());
        }
        
        request.getRequestDispatcher("/relaciones.jsp").forward(request, response);
    }
    
    private void guardarRelacion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String personaOrigenId = request.getParameter("personaOrigenId");
        String personaDestinoId = request.getParameter("personaDestinoId");
        String tipoRelacion = request.getParameter("tipoRelacion");
        
        if (tipoRelacion == null || tipoRelacion.trim().isEmpty()) {
            tipoRelacion = "CONOCE";
        }
        
        if (personaOrigenId == null || personaDestinoId == null) {
            request.setAttribute("error", "Datos incompletos para crear la relación");
            mostrarFormularioRelacion(request, response);
            return;
        }
        
        if (personaOrigenId.equals(personaDestinoId)) {
            request.setAttribute("error", "No se puede relacionar una persona consigo misma");
            mostrarFormularioRelacion(request, response);
            return;
        }
        
        try {
            if (personaDB.existeRelacion(personaOrigenId, personaDestinoId, tipoRelacion)) {
                request.setAttribute("error", "Esta relación ya existe");
                mostrarFormularioRelacion(request, response);
                return;
            }
            
            boolean ok = personaDB.crearRelacion(personaOrigenId, personaDestinoId, tipoRelacion);
            
            if (ok) {
                request.setAttribute("mensaje", "Relación " + tipoRelacion + " creada exitosamente");
            } else {
                request.setAttribute("error", "Error al crear la relación");
            }
        } catch (Exception e) {
            logger.error("Error guardando relación", e);
            request.setAttribute("error", "Excepción: " + e.getMessage());
        }
        
        mostrarFormularioRelacion(request, response);
    }
    
    private void eliminarRelacion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String personaOrigenId = request.getParameter("origenId");
        String personaDestinoId = request.getParameter("destinoId");
        String tipoRelacion = request.getParameter("tipoRelacion");
        
        try {
            boolean ok = personaDB.eliminarRelacion(personaOrigenId, personaDestinoId, tipoRelacion);
            if (ok) {
                request.setAttribute("mensaje", "Relación " + tipoRelacion + " eliminada exitosamente");
            } else {
                request.setAttribute("error", "Error al eliminar la relación");
            }
        } catch (Exception e) {
            logger.error("Error eliminando relación", e);
            request.setAttribute("error", "Excepción: " + e.getMessage());
        }
        
        mostrarFormularioRelacion(request, response);
    }
}