package co.com.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import co.com.bd.BaseDatos;
import co.com.manager.MateriasManager;
@Path("WsColegio")
public class WsColegio {
	
	@GET
    @Path("isNumeroParImpar")
    @Produces(MediaType.TEXT_PLAIN)
    public String isNumeroParImpar(@QueryParam("numero") Integer numero){
        String isParImpar = "";
        
        if (numero % 2 == 0) {
        	isParImpar = "Par";
        	
        } else {
        	isParImpar = "Impar";
        }
        
        return isParImpar;
        
    }
	
	@GET
    @Path("isNumeroParImparJSon")
    @Produces(MediaType.APPLICATION_JSON)
    public String isNumeroParImparJSon(@QueryParam("numero") Integer numero){
        boolean isPar = false;
        boolean isImpar = false;
        
        if (numero % 2 == 0) {
        	isPar = true;
        	
        } else {
        	isImpar = true;
        }
        
        
        JsonObject jsonRespuesta = new JsonObject();
        jsonRespuesta.addProperty("isPar", isPar);
        jsonRespuesta.addProperty("isImpar", isImpar);
        
        return jsonRespuesta.toString();
        
    }
	
	@GET
	@Path("/getMateriasSinBd")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public String getMateriasSinBd() {
		Gson gson = new Gson();
		List<Materia> materias = new ArrayList<Materia>();

		for (int i = 0; i < 3 ; i++) {
			
			Materia mat = new Materia();
			mat.setIdMateria(i);
			mat.setNombre("Materia " + i);
			
			materias.add(mat);
		}
	
		return gson.toJson(materias);
	}
	
	@GET
	@Path("/getMateriasSinBdManager")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public String getMateriasSinBdManager() {
		Gson gson = new Gson();
		MateriasManager materiasManager = new MateriasManager();
		List<Materia> listMaterias = materiasManager.getTodasLasMateriasSinBd();
	
		return gson.toJson(listMaterias);
		
	}
	
	@GET
	@Path("/getMaterias")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public String getMaterias() {
		Gson gson = new Gson();
		List<Materia> materias = new ArrayList<Materia>();
		
		ResultSet rs;
		PreparedStatement ps;
		
		try {
			Connection conn = BaseDatos.getConnection();
			ps = conn.prepareStatement("SELECT  * from Materias");
			rs = ps.executeQuery();
			
			while(rs.next()) {
				Materia mat = new Materia();
				mat.setIdMateria(rs.getInt("idMateria"));
				mat.setNombre(rs.getString("nombre"));
				
				materias.add(mat);
			}
			
//			Materia mat = new Materia();
//			mat.setIdMateria(1);
//			mat.setNombre("Fisica");
//			
//			materias.add(mat);
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return gson.toJson(materias);
	}
	
	@POST
	@Path("/getMateriasById")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public String getMateriasById(String idMateria) {
		Gson gson = new Gson();
		List<Materia> materias = new ArrayList<Materia>();
		
		ResultSet rs;
		PreparedStatement ps;
		
		try {
			Connection conn = BaseDatos.getConnection();
			ps = conn.prepareStatement("SELECT  * from Materias WHERE idMateria = ?");
			ps.setInt(1, Integer.valueOf(idMateria));
			rs = ps.executeQuery();
			
			while(rs.next()) {
				Materia mat = new Materia();
				mat.setIdMateria(rs.getInt("idMateria"));
				mat.setNombre(rs.getString("nombre"));
				
				materias.add(mat);
			}
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
		return gson.toJson(materias);
	}
	
	
	
	@POST
	@Path("/getMateriasByIdJson")
	@Consumes({ MediaType.APPLICATION_JSON })
	@Produces({ MediaType.APPLICATION_JSON })
	public String getMateriasByIdJson(String materia) {
		Gson gson = new Gson();
		MateriaInput materiaInput = gson.fromJson(materia, MateriaInput.class);
		List<Materia> materias = new ArrayList<Materia>();
		
		ResultSet rs;
		PreparedStatement ps;
		
		try {
			Connection conn = BaseDatos.getConnection();
			ps = conn.prepareStatement("SELECT  * from Materias WHERE idMateria = ?");
			ps.setInt(1, materiaInput.getIdMateria());
			rs = ps.executeQuery();
			
			while(rs.next()) {
				Materia mat = new Materia();
				mat.setIdMateria(rs.getInt("idMateria"));
				mat.setNombre(rs.getString("nombre"));
				
				materias.add(mat);
			}
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
		return gson.toJson(materias);
	}
	
	// All students
	@GET
	@Path("/getEstudiantes")
	@Produces(MediaType.APPLICATION_JSON)
	public String getEstudiantes() {
	    Gson gson = new Gson();
	    List<Estudiante> estudiantes = new ArrayList<>();

	    try (Connection conn = BaseDatos.getConnection();
	         PreparedStatement ps = conn.prepareStatement("SELECT * FROM Estudiantes");
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            Estudiante est = new Estudiante();
	            est.setIdEstudiante(rs.getInt("idEstudiante"));
	            est.setNombre(rs.getString("nombre"));
	            est.setIdentificacion(rs.getString("identificacion"));
	            estudiantes.add(est);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return gson.toJson(estudiantes);
	}
	
	// Student by identification
	@POST
	@Path("/getEstudianteByIdentificacion")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public String getEstudianteByIdentificacion(String estudianteJson) {
	    Gson gson = new Gson();
	    EstudianteInput input = gson.fromJson(estudianteJson, EstudianteInput.class);
	    List<Estudiante> estudiantes = new ArrayList<>();

	    try (Connection conn = BaseDatos.getConnection();
	         PreparedStatement ps = conn.prepareStatement("SELECT * FROM Estudiantes WHERE identificacion = ?")) {

	        ps.setString(1, ((EstudianteInput) input).getIdentificacion());
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            Estudiante est = new Estudiante();
	            est.setIdEstudiante(rs.getInt("idEstudiante"));
	            est.setNombre(rs.getString("nombre"));
	            est.setIdentificacion(rs.getString("identificacion"));
	            estudiantes.add(est);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return gson.toJson(estudiantes);
	}

	// Students and subjects
	
	@POST
	@Path("/getEstudianteConMaterias")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public String getEstudianteConMaterias(String estudianteJson) {
	    Gson gson = new Gson();
	    EstudianteInput input = gson.fromJson(estudianteJson, EstudianteInput.class);
	    EstudianteMaterias estudianteMaterias = new EstudianteMaterias();
	    List<Materia> materias = new ArrayList<>();

	    try (Connection conn = BaseDatos.getConnection()) {
	        // Student information
	        PreparedStatement psEst = conn.prepareStatement("SELECT * FROM Estudiantes WHERE idEstudiante = ?");
	        psEst.setInt(1, input.getIdEstudiante());
	        ResultSet rsEst = psEst.executeQuery();

	        if (rsEst.next()) {
	            estudianteMaterias.setIdEstudiante(rsEst.getInt("idEstudiante"));
	            estudianteMaterias.setNombre(rsEst.getString("nombre"));
	            estudianteMaterias.setIdentificacion(rsEst.getString("identificacion"));
	        }
 
	        // Subjects
	        PreparedStatement psMat = conn.prepareStatement(
	            "SELECT m.* FROM Materias m " +
	            "INNER JOIN EstudianteMateria em ON em.idMateria = m.idMateria " +
	            "WHERE em.idEstudiante = ?"
	        );
	        psMat.setInt(1, input.getIdEstudiante());
	        ResultSet rsMat = psMat.executeQuery();

	        while (rsMat.next()) {
	            Materia mat = new Materia();
	            mat.setIdMateria(rsMat.getInt("idMateria"));
	            mat.setNombre(rsMat.getString("nombre"));
	            materias.add(mat);
	        }

	        estudianteMaterias.setMaterias(materias);

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return gson.toJson(estudianteMaterias);
	}

	
	// Insert a students
	
	@POST
	@Path("/insertEstudiante")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public String insertEstudiante(String estudianteJson) {
	    Gson gson = new Gson();
	    Estudiante estudiante = gson.fromJson(estudianteJson, Estudiante.class);
	    JsonObject response = new JsonObject();

	    try (Connection conn = BaseDatos.getConnection();
	         PreparedStatement ps = conn.prepareStatement(
	                 "INSERT INTO Estudiantes (nombre, identificacion) VALUES (?, ?)")) {

	        ps.setString(1, estudiante.getNombre());
	        ps.setString(2, estudiante.getIdentificacion());
	        int rowsInserted = ps.executeUpdate();

	        response.addProperty("success", rowsInserted > 0);
	        response.addProperty("message", rowsInserted > 0 ? "Estudiante insertado correctamente." : "No se pudo insertar.");

	    } catch (SQLException e) {
	        e.printStackTrace();
	        response.addProperty("success", false);
	        response.addProperty("message", "Error en el servidor: " + e.getMessage());
	    }

	    return response.toString();
	}

	
}
