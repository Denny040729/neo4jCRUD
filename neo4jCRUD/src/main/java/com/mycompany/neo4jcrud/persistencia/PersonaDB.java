package com.mycompany.neo4jcrud.persistencia;

import com.mycompany.neo4jcrud.modelo.Persona;
import org.neo4j.driver.Driver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.types.Node;
import org.neo4j.driver.types.Relationship;

public class PersonaDB {
    private static final Logger logger = LoggerFactory.getLogger(PersonaDB.class);
    private final Driver driver;

    public PersonaDB(Driver driver) {
        this.driver = driver;
    }

    public String validar(String nombres, String apellidos, String fechaNacStr, String experienciaStr) {
        if (nombres == null || nombres.trim().isEmpty())
            return "El nombre es obligatorio";
        if (apellidos == null || apellidos.trim().isEmpty())
            return "El apellido es obligatorio";
        if (fechaNacStr == null || fechaNacStr.trim().isEmpty())
            return "La fecha de nacimiento es obligatoria";
        try {
            LocalDate.parse(fechaNacStr);
        } catch (Exception e) {
            return "Formato de fecha inválido (use yyyy-MM-dd)";
        }
        try {
            int exp = Integer.parseInt(experienciaStr);
            if (exp < 0 || exp > 50) return "Experiencia debe estar entre 0 y 50 años";
        } catch (NumberFormatException e) {
            return "Experiencia debe ser un número entero";
        }
        return "";
    }

    public boolean insertar(String nombres, String apellidos, String fechaNacStr, String experienciaStr) {
        try {
            String id = java.util.UUID.randomUUID().toString();
            LocalDate fechaNac = LocalDate.parse(fechaNacStr);
            int experiencia = Integer.parseInt(experienciaStr);
            
            String cypher = "CREATE (p:Persona {id: $id, nombres: $nombres, apellidos: $apellidos, fechaNac: $fechaNac, experiencia: $experiencia})";
            Map<String, Object> params = Map.of(
                "id", id,
                "nombres", nombres,
                "apellidos", apellidos,
                "fechaNac", fechaNac.toString(),
                "experiencia", experiencia
            );
            
            try (Session session = driver.session()) {
                var summary = session.executeWrite(tx -> tx.run(cypher, params).consume());
                return summary.counters().nodesCreated() > 0;
            }
        } catch (Exception e) {
            logger.error("Error insertando persona", e);
            return false;
        }
    }
    
    public boolean editar(String codigo, String nombres, String apellidos, String fechaNacStr, String experienciaStr) throws Exception {
        LocalDate fechaNac = LocalDate.parse(fechaNacStr);
        int experiencia = Integer.parseInt(experienciaStr);

        String cypher = "MATCH (p:Persona {id: $id}) SET p.nombres = $nombres, p.apellidos = $apellidos, p.fechaNac = $fechaNac, p.experiencia = $experiencia";
        Map<String, Object> params = Map.of(
            "id", codigo,
            "nombres", nombres,
            "apellidos", apellidos,
            "fechaNac", fechaNac.toString(),
            "experiencia", experiencia
        );

        try (Session session = driver.session()) {
            Result result = session.run(cypher, params);
            return result.consume().counters().propertiesSet() > 0;
        } catch (Exception e) {
            logger.error("Error editando persona", e);
            throw e;
        }
    }

    public boolean eliminar(String codigo) throws Exception {
        String cypher = "MATCH (p:Persona {id: $id}) DETACH DELETE p";
        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("id", codigo));
            return result.consume().counters().nodesDeleted() > 0;
        } catch (Exception e) {
            logger.error("Error eliminando persona", e);
            throw e;
        }
    }

    public Persona buscar(String codigo) throws Exception {
        String cypher = "MATCH (p:Persona {id: $id}) RETURN p";
        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("id", codigo));
            if (result.hasNext()) {
                org.neo4j.driver.Record row = result.next();
                Node node = row.get("p").asNode();
                return new Persona(
                    node.get("id").asString(),
                    node.get("nombres").asString(),
                    node.get("apellidos").asString(),
                    LocalDate.parse(node.get("fechaNac").asString()),
                    node.get("experiencia").asInt()
                );
            }
            return null;
        }
    }

    public List<Persona> getPersonas() throws Exception {
        String cypher = "MATCH (p:Persona) RETURN p ORDER BY p.apellidos";
        List<Persona> personas = new ArrayList<>();
        try (Session session = driver.session()) {
            Result result = session.run(cypher);
            while (result.hasNext()) {
                org.neo4j.driver.Record row = result.next();
                Node node = row.get("p").asNode();
                Persona p = new Persona(
                    node.get("id").asString(),
                    node.get("nombres").asString(),
                    node.get("apellidos").asString(),
                    LocalDate.parse(node.get("fechaNac").asString()),
                    node.get("experiencia").asInt()
                );
                personas.add(p);
            }
        }
        return personas;
    }
    
    // ==================== MÉTODOS PARA RELACIONES (SOPORTA TODOS LOS TIPOS) ====================
    
    public boolean crearRelacion(String personaOrigenId, String personaDestinoId, String tipoRelacion) throws Exception {
        String cypher = "MATCH (a:Persona {id: $origenId}) " +
                       "MATCH (b:Persona {id: $destinoId}) " +
                       "CREATE (a)-[r:" + tipoRelacion + " {fecha: datetime()}]->(b) " +
                       "RETURN r";
        
        Map<String, Object> params = Map.of(
            "origenId", personaOrigenId,
            "destinoId", personaDestinoId
        );
        
        try (Session session = driver.session()) {
            Result result = session.run(cypher, params);
            return result.hasNext();
        } catch (Exception e) {
            logger.error("Error creando relación", e);
            throw e;
        }
    }
    
    public boolean existeRelacion(String personaOrigenId, String personaDestinoId, String tipoRelacion) throws Exception {
        String cypher = "MATCH (a:Persona {id: $origenId})-[r:" + tipoRelacion + "]->(b:Persona {id: $destinoId}) RETURN r";
        
        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("origenId", personaOrigenId, "destinoId", personaDestinoId));
            return result.hasNext();
        }
    }
    
    public List<Map<String, Object>> getRelacionesDePersona(String personaId) throws Exception {
        String cypher = "MATCH (a:Persona {id: $id})-[r]->(b:Persona) " +
                       "RETURN b.id as id, b.nombres as nombres, b.apellidos as apellidos, " +
                       "type(r) as tipoRelacion, r.fecha as fechaRelacion " +
                       "ORDER BY b.apellidos";
        
        List<Map<String, Object>> relaciones = new ArrayList<>();
        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("id", personaId));
            while (result.hasNext()) {
                relaciones.add(result.next().asMap());
            }
        }
        return relaciones;
    }
    
    public boolean eliminarRelacion(String personaOrigenId, String personaDestinoId, String tipoRelacion) throws Exception {
        String cypher = "MATCH (a:Persona {id: $origenId})-[r:" + tipoRelacion + "]->(b:Persona {id: $destinoId}) DELETE r";
        
        try (Session session = driver.session()) {
            Result result = session.run(cypher, Map.of("origenId", personaOrigenId, "destinoId", personaDestinoId));
            return result.consume().counters().relationshipsDeleted() > 0;
        }
    }
    
    public List<Persona> getTodasPersonas() throws Exception {
        return getPersonas();
    }
}