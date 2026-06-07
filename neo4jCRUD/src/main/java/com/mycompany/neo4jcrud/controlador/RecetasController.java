package com.mycompany.neo4jcrud.controlador;

import com.mycompany.neo4jcrud.bean.neo4jBean;
import com.mycompany.neo4jcrud.modelo.Ingrediente;
import com.mycompany.neo4jcrud.modelo.Receta;
import com.mycompany.neo4jcrud.modelo.RecetaRequest;
import com.mycompany.neo4jcrud.persistencia.RecetaDB;
import jakarta.inject.Inject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(name = "RecetasController", urlPatterns = {"/recetas"})
public class RecetasController extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RecetasController.class);

    @Inject
    private neo4jBean neo4jBean;

    private RecetaDB recetaDB;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (neo4jBean == null) {
            neo4jBean = new neo4jBean();
        }
        recetaDB = new RecetaDB(neo4jBean.getDriver());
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
        if (accion == null) {
            accion = "listar";
        }

        logger.info("Accion de recetas recibida: {}", accion);

        switch (accion) {
            case "agregar":
                crearReceta(request, response);
                break;
            case "guardar":
                guardarReceta(request, response);
                break;
            case "editar":
                editarReceta(request, response);
                break;
            case "eliminar":
                eliminarReceta(request, response);
                break;
            case "listar":
            default:
                listarRecetas(null, request, response);
                break;
        }
    }

    private void listarRecetas(String mensaje, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("lista_recetas", recetaDB.getRecetas());
        if (mensaje != null) {
            request.setAttribute("mensaje", mensaje);
        }
        request.getRequestDispatcher("/recetas.jsp").forward(request, response);
    }

    private void crearReceta(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("receta", new RecetaRequest());
        request.setAttribute("errores", null);
        request.getRequestDispatcher("/formularioreceta.jsp").forward(request, response);
    }

    private void editarReceta(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        Receta receta = recetaDB.buscar(codigo);

        if (receta == null) {
            listarRecetas("Receta no encontrada", request, response);
            return;
        }

        request.setAttribute("receta", new RecetaRequest(receta));
        request.setAttribute("errores", null);
        request.getRequestDispatcher("/formularioreceta.jsp").forward(request, response);
    }

    private void eliminarReceta(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = request.getParameter("codigo");
        boolean ok = recetaDB.eliminar(codigo);
        listarRecetas(ok ? "Receta eliminada correctamente" : "Error al eliminar la receta", request, response);
    }

    private void guardarReceta(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RecetaRequest receta = construirRecetaRequest(request);
        String errores = recetaDB.validar(
                receta.getNombre_plato(),
                receta.getTiempo_preparacion(),
                receta.getPorciones(),
                receta.getDificultad()
        );

        if (!errores.isEmpty()) {
            request.setAttribute("receta", receta);
            request.setAttribute("errores", errores);
            request.getRequestDispatcher("/formularioreceta.jsp").forward(request, response);
            return;
        }

        boolean ok;
        if (receta.getId() == null || receta.getId().isBlank()) {
            ok = recetaDB.insertar(
                    receta.getNombre_plato(),
                    receta.getTiempo_preparacion(),
                    receta.getPorciones(),
                    receta.getDificultad(),
                    receta.getTipoComida(),
                    receta.getRegion(),
                    receta.getIngredientes(),
                    receta.getInstrucciones()
            );
        } else {
            ok = recetaDB.editar(
                    receta.getId(),
                    receta.getNombre_plato(),
                    receta.getTiempo_preparacion(),
                    receta.getPorciones(),
                    receta.getDificultad(),
                    receta.getTipoComida(),
                    receta.getRegion(),
                    receta.getIngredientes(),
                    receta.getInstrucciones()
            );
        }

        listarRecetas(ok ? "Receta guardada correctamente" : "Error al guardar la receta", request, response);
    }

    private RecetaRequest construirRecetaRequest(HttpServletRequest request) {
        RecetaRequest receta = new RecetaRequest();
        receta.setId(valor(request, "codigo", ""));
        receta.setNombre_plato(valor(request, "nombre_plato", ""));
        receta.setTiempo_preparacion(valor(request, "tiempo_preparacion", "0"));
        receta.setPorciones(valor(request, "porciones", "0"));
        receta.setDificultad(valor(request, "dificultad", ""));
        receta.setTipoComida(valor(request, "tipoComida", ""));
        receta.setRegion(valor(request, "region", ""));
        receta.setIngredientes(obtenerIngredientes(request));
        receta.setInstrucciones(obtenerInstrucciones(request));
        return receta;
    }

    private List<Ingrediente> obtenerIngredientes(HttpServletRequest request) {
        String[] nombres = request.getParameterValues("nombre[]");
        String[] cantidades = request.getParameterValues("cantidad[]");
        String[] unidades = request.getParameterValues("unidad[]");
        List<Ingrediente> ingredientes = new ArrayList<>();

        if (nombres == null) {
            return ingredientes;
        }

        for (int i = 0; i < nombres.length; i++) {
            if (nombres[i] == null || nombres[i].isBlank()) {
                continue;
            }
            String unidad = unidades != null && i < unidades.length ? unidades[i] : "";
            ingredientes.add(new Ingrediente(nombres[i], parseEntero(cantidades, i), unidad));
        }

        return ingredientes;
    }

    private List<String> obtenerInstrucciones(HttpServletRequest request) {
        String[] pasos = request.getParameterValues("instruccion[]");
        List<String> instrucciones = new ArrayList<>();

        if (pasos != null) {
            for (String paso : pasos) {
                if (paso != null && !paso.isBlank()) {
                    instrucciones.add(paso);
                }
            }
        }

        return instrucciones;
    }

    private int parseEntero(String[] valores, int indice) {
        if (valores == null || indice >= valores.length || valores[indice] == null || valores[indice].isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(valores[indice]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String valor(HttpServletRequest request, String nombre, String valorDefecto) {
        String valor = request.getParameter(nombre);
        return valor == null ? valorDefecto : valor;
    }
}
