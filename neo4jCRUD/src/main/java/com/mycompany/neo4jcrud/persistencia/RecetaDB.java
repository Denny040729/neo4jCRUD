package com.mycompany.neo4jcrud.persistencia;

import com.mycompany.neo4jcrud.modelo.Ingrediente;
import com.mycompany.neo4jcrud.modelo.Receta;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RecetaDB {
    private static final Logger logger = LoggerFactory.getLogger(RecetaDB.class);
    private final Driver driver;

    public RecetaDB(Driver driver) {
        this.driver = driver;
        crearRestricciones();
    }

    public List<Receta> getRecetas() {
        List<Receta> recetas = new ArrayList<>();
        String cypher = """
                MATCH (r:Receta)
                RETURN r.id AS id,
                       r.nombre_plato AS nombre_plato,
                       r.tiempo_preparacion AS tiempo_preparacion,
                       r.porciones AS porciones,
                       r.dificultad AS dificultad
                ORDER BY r.nombre_plato
                """;

        try (Session session = driver.session()) {
            Result result = session.run(cypher);
            while (result.hasNext()) {
                Receta receta = mapearReceta(result.next());
                cargarDetalles(session, receta);
                recetas.add(receta);
            }
        } catch (Exception e) {
            logger.error("Error listando recetas", e);
        }

        return recetas;
    }

    public Receta buscar(String codigo) {
        String cypher = """
                MATCH (r:Receta {id: $id})
                RETURN r.id AS id,
                       r.nombre_plato AS nombre_plato,
                       r.tiempo_preparacion AS tiempo_preparacion,
                       r.porciones AS porciones,
                       r.dificultad AS dificultad
                """;

        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("id", codigo));
            if (!result.hasNext()) {
                return null;
            }
            Receta receta = mapearReceta(result.next());
            cargarDetalles(session, receta);
            return receta;
        } catch (Exception e) {
            logger.error("Error buscando receta", e);
            return null;
        }
    }

    public boolean insertar(String nombrePlato, String tiempo, String porciones, String dificultad,
                            String tipoComida, String region, List<Ingrediente> ingredientes, List<String> instrucciones) {
        String id = UUID.randomUUID().toString();
        String cypher = """
                CREATE (:Receta {
                    id: $id,
                    nombre_plato: $nombre_plato,
                    tiempo_preparacion: $tiempo_preparacion,
                    porciones: $porciones,
                    dificultad: $dificultad
                })
                """;

        try (Session session = driver.session()) {
            session.run(cypher, Map.of(
                    "id", id,
                    "nombre_plato", nombrePlato,
                    "tiempo_preparacion", Integer.parseInt(tiempo),
                    "porciones", Integer.parseInt(porciones),
                    "dificultad", dificultad
            )).consume();

            guardarIngredientes(session, id, ingredientes);
            guardarInstrucciones(session, id, instrucciones);
            guardarClasificacion(session, id, tipoComida, region);
            return true;
        } catch (Exception e) {
            logger.error("Error insertando receta", e);
            return false;
        }
    }

    public boolean editar(String codigo, String nombrePlato, String tiempo, String porciones, String dificultad,
                          String tipoComida, String region, List<Ingrediente> ingredientes, List<String> instrucciones) {
        String cypher = """
                MATCH (r:Receta {id: $id})
                SET r.nombre_plato = $nombre_plato,
                    r.tiempo_preparacion = $tiempo_preparacion,
                    r.porciones = $porciones,
                    r.dificultad = $dificultad
                """;

        try (Session session = driver.session()) {
            session.run(cypher, Map.of(
                    "id", codigo,
                    "nombre_plato", nombrePlato,
                    "tiempo_preparacion", Integer.parseInt(tiempo),
                    "porciones", Integer.parseInt(porciones),
                    "dificultad", dificultad
            )).consume();

            borrarDetalles(session, codigo);
            borrarClasificacion(session, codigo);
            guardarIngredientes(session, codigo, ingredientes);
            guardarInstrucciones(session, codigo, instrucciones);
            guardarClasificacion(session, codigo, tipoComida, region);
            limpiarIngredientesSinUso(session);
            limpiarClasificacionesSinUso(session);
            return true;
        } catch (Exception e) {
            logger.error("Error editando receta", e);
            return false;
        }
    }

    public boolean eliminar(String codigo) {
        try (Session session = driver.session()) {
            borrarDetalles(session, codigo);
            session.run("MATCH (r:Receta {id: $id}) DETACH DELETE r", Map.of("id", codigo)).consume();
            limpiarIngredientesSinUso(session);
            limpiarClasificacionesSinUso(session);
            return true;
        } catch (Exception e) {
            logger.error("Error eliminando receta", e);
            return false;
        }
    }

    public String validar(String nombrePlato, String tiempo, String porciones, String dificultad) {
        StringBuilder resultado = new StringBuilder();

        if (nombrePlato == null || nombrePlato.isBlank()) {
            resultado.append("<p>El nombre del plato no puede estar vacio.</p>");
        }
        if (tiempo == null || tiempo.isBlank() || !tiempo.matches("^[0-9]+$")) {
            resultado.append("<p>El tiempo debe ser un numero.</p>");
        }
        if (porciones == null || porciones.isBlank() || !porciones.matches("^[0-9]+$")) {
            resultado.append("<p>Las porciones deben ser un numero.</p>");
        }
        if (dificultad == null || dificultad.isBlank()) {
            resultado.append("<p>La dificultad no puede estar vacia.</p>");
        }

        return resultado.toString();
    }

    private void crearRestricciones() {
        try (Session session = driver.session()) {
            session.run("CREATE CONSTRAINT receta_id IF NOT EXISTS FOR (r:Receta) REQUIRE r.id IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT ingrediente_nombre IF NOT EXISTS FOR (i:Ingrediente) REQUIRE i.nombre IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT tipo_comida_nombre IF NOT EXISTS FOR (t:TipoComida) REQUIRE t.nombre IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT region_nombre IF NOT EXISTS FOR (r:Region) REQUIRE r.nombre IS UNIQUE").consume();
        } catch (Exception e) {
            logger.error("Error creando restricciones de recetas", e);
        }
    }

    private Receta mapearReceta(Record record) {
        Receta receta = new Receta();
        receta.setId(record.get("id").asString(""));
        receta.setNombre_plato(record.get("nombre_plato").asString(""));
        receta.setTiempo_preparacion(record.get("tiempo_preparacion").asInt(0));
        receta.setPorciones(record.get("porciones").asInt(0));
        receta.setDificultad(record.get("dificultad").asString(""));
        return receta;
    }

    private void cargarDetalles(Session session, Receta receta) {
        receta.setIngredientes(cargarIngredientes(session, receta.getId()));
        receta.setInstrucciones(cargarInstrucciones(session, receta.getId()));
        cargarClasificacion(session, receta);
    }

    private List<Ingrediente> cargarIngredientes(Session session, String recetaId) {
        List<Ingrediente> ingredientes = new ArrayList<>();
        String cypher = """
                MATCH (:Receta {id: $id})-[u:USA]->(i:Ingrediente)
                RETURN i.nombre AS nombre, u.cantidad AS cantidad, u.unidad AS unidad
                ORDER BY i.nombre
                """;

        Result result = session.run(cypher, Map.of("id", recetaId));
        while (result.hasNext()) {
            Record record = result.next();
            ingredientes.add(new Ingrediente(
                    record.get("nombre").asString(""),
                    record.get("cantidad").asInt(0),
                    record.get("unidad").asString("")
            ));
        }
        return ingredientes;
    }

    private List<String> cargarInstrucciones(Session session, String recetaId) {
        List<String> instrucciones = new ArrayList<>();
        String cypher = """
                MATCH (:Receta {id: $id})-[rel:TIENE_PASO]->(p:Paso)
                RETURN p.texto AS texto
                ORDER BY rel.orden
                """;

        Result result = session.run(cypher, Map.of("id", recetaId));
        while (result.hasNext()) {
            instrucciones.add(result.next().get("texto").asString(""));
        }
        return instrucciones;
    }

    private void guardarIngredientes(Session session, String recetaId, List<Ingrediente> ingredientes) {
        if (ingredientes == null) {
            return;
        }

        String cypher = """
                MATCH (r:Receta {id: $recetaId})
                MERGE (i:Ingrediente {nombre: $nombre})
                MERGE (r)-[u:USA]->(i)
                SET u.cantidad = $cantidad,
                    u.unidad = $unidad
                """;

        for (Ingrediente ingrediente : ingredientes) {
            if (ingrediente.getNombre() == null || ingrediente.getNombre().isBlank()) {
                continue;
            }
            session.run(cypher, Map.of(
                    "recetaId", recetaId,
                    "nombre", ingrediente.getNombre().trim(),
                    "cantidad", ingrediente.getCantidad(),
                    "unidad", ingrediente.getUnidad() == null ? "" : ingrediente.getUnidad().trim()
            )).consume();
        }
    }

    private void guardarInstrucciones(Session session, String recetaId, List<String> instrucciones) {
        if (instrucciones == null) {
            return;
        }

        String cypher = """
                MATCH (r:Receta {id: $recetaId})
                CREATE (p:Paso {id: $id, texto: $texto, orden: $orden})
                CREATE (r)-[:TIENE_PASO {orden: $orden}]->(p)
                """;

        int orden = 1;
        for (String instruccion : instrucciones) {
            if (instruccion == null || instruccion.isBlank()) {
                continue;
            }
            Map<String, Object> params = new HashMap<>();
            params.put("recetaId", recetaId);
            params.put("id", UUID.randomUUID().toString());
            params.put("texto", instruccion.trim());
            params.put("orden", orden++);
            session.run(cypher, params).consume();
        }
    }

    private void borrarDetalles(Session session, String recetaId) {
        session.run("MATCH (:Receta {id: $id})-[u:USA]->(:Ingrediente) DELETE u", Map.of("id", recetaId)).consume();
        session.run("MATCH (:Receta {id: $id})-[rel:TIENE_PASO]->(p:Paso) DELETE rel, p", Map.of("id", recetaId)).consume();
    }

    private void limpiarIngredientesSinUso(Session session) {
        session.run("MATCH (i:Ingrediente) WHERE NOT (i)<-[:USA]-(:Receta) DELETE i").consume();
    }

    private void cargarClasificacion(Session session, Receta receta) {
        String cypher = """
                MATCH (r:Receta {id: $id})
                OPTIONAL MATCH (r)-[:ES_TIPO_DE]->(t:TipoComida)
                OPTIONAL MATCH (r)-[:PERTENECE_A_REGION]->(g:Region)
                RETURN t.nombre AS tipoComida, g.nombre AS region
                """;

        Result result = session.run(cypher, Map.of("id", receta.getId()));
        if (result.hasNext()) {
            Record record = result.next();
            receta.setTipoComida(record.get("tipoComida").isNull() ? "" : record.get("tipoComida").asString(""));
            receta.setRegion(record.get("region").isNull() ? "" : record.get("region").asString(""));
        }
    }

    private void guardarClasificacion(Session session, String recetaId, String tipoComida, String region) {
        if (tipoComida != null && !tipoComida.isBlank()) {
            String cypherTipo = """
                    MATCH (r:Receta {id: $recetaId})
                    MERGE (t:TipoComida {nombre: $nombre})
                    MERGE (r)-[:ES_TIPO_DE]->(t)
                    """;
            session.run(cypherTipo, Map.of("recetaId", recetaId, "nombre", tipoComida.trim())).consume();
        }

        if (region != null && !region.isBlank()) {
            String cypherRegion = """
                    MATCH (r:Receta {id: $recetaId})
                    MERGE (g:Region {nombre: $nombre})
                    MERGE (r)-[:PERTENECE_A_REGION]->(g)
                    """;
            session.run(cypherRegion, Map.of("recetaId", recetaId, "nombre", region.trim())).consume();
        }
    }

    private void borrarClasificacion(Session session, String recetaId) {
        session.run("MATCH (:Receta {id: $id})-[rel:ES_TIPO_DE]->(:TipoComida) DELETE rel", Map.of("id", recetaId)).consume();
        session.run("MATCH (:Receta {id: $id})-[rel:PERTENECE_A_REGION]->(:Region) DELETE rel", Map.of("id", recetaId)).consume();
    }

    private void limpiarClasificacionesSinUso(Session session) {
        session.run("MATCH (t:TipoComida) WHERE NOT (t)<-[:ES_TIPO_DE]-(:Receta) DELETE t").consume();
        session.run("MATCH (r:Region) WHERE NOT (r)<-[:PERTENECE_A_REGION]-(:Receta) DELETE r").consume();
    }
}
