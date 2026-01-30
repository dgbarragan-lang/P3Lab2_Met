/**
 * 
 */
package gestion_usuarios;

import Model.*;
import DataBase.*;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.BsonObjectId;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.mongodb.client.FindIterable;


@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas mockeadas para UsuarioDAO")
class UsuarioDAOMockTest {
    
    @Mock
    private MongoCollection<Document> collectionMock;
    
    @Mock
    private FindIterable<Document> findIterableMock;
    
    @Mock
    private MongoCursor<Document> cursorMock;
    
    @Mock
    private InsertOneResult insertResultMock;
    
    @Mock
    private UpdateResult updateResultMock;
    
    @Mock
    private DeleteResult deleteResultMock;
    
    @InjectMocks
    private UsuarioDAO usuarioDAO;
    
    private Usuario usuarioTest;
    private ObjectId testId;
    private Document testDocument;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    @BeforeEach
    void setUp() {
        testId = new ObjectId();
        
        usuarioTest = new Usuario(
            "Test Mock",
            "test.mock@hospital.com",
            "+34 600 123 456",
            Rol.DOCTOR,
            Estado.ACTIVO
        );
        usuarioTest.setId(testId);
        
        testDocument = new Document("_id", testId)
            .append("nombre", "Test Mock")
            .append("email", "test.mock@hospital.com")
            .append("telefono", "+34 600 123 456")
            .append("rol", "Doctor")
            .append("estado", "🟢 Activio")
            .append("ultimo_acceso", LocalDate.now().format(FORMATTER));
    }
    
    @Test
    @DisplayName("Obtener todos los usuarios - Mock")
    void testGetAllUsuariosMock() {
        // Given
        Document doc2 = new Document("_id", new ObjectId())
            .append("nombre", "Otro Usuario")
            .append("email", "otro@test.com")
            .append("telefono", "+34 600 999 999")
            .append("rol", "Paciente")
            .append("estado", "🟢 Activio")
            .append("ultimo_acceso", "01/01/2026");
        
        when(cursorMock.hasNext()).thenReturn(true, true, false);
        when(cursorMock.next()).thenReturn(testDocument, doc2);
        when(findIterableMock.iterator()).thenReturn(cursorMock);
        when(collectionMock.find()).thenReturn(findIterableMock);
        
        // When
        List<Usuario> usuarios = usuarioDAO.getAllUsuarios();
        
        // Then
        assertNotNull(usuarios);
        assertEquals(2, usuarios.size());
        assertEquals("Test Mock", usuarios.get(0).getNombre());
        assertEquals("Otro Usuario", usuarios.get(1).getNombre());
        
        verify(collectionMock).find();
        verify(cursorMock, times(3)).hasNext();
        verify(cursorMock, times(2)).next();
    }
    
    @Test
    @DisplayName("Buscar usuarios - Mock")
    void testBuscarUsuariosMock() {
        // Given
        when(cursorMock.hasNext()).thenReturn(true, false);
        when(cursorMock.next()).thenReturn(testDocument);
        when(findIterableMock.iterator()).thenReturn(cursorMock);
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        
        // When
        List<Usuario> resultados = usuarioDAO.buscarUsuarios("test");
        
        // Then
        assertNotNull(resultados);
        assertEquals(1, resultados.size());
        assertEquals("test.mock@hospital.com", resultados.get(0).getEmail());
        
        verify(collectionMock).find(any(Bson.class));
    }
    
    @Test
    @DisplayName("Agregar usuario exitoso - Mock")
    void testAgregarUsuarioExitosoMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(null); // Email no existe
        
        when(collectionMock.insertOne(any(Document.class))).thenReturn(insertResultMock);
        
        // Crear un BsonObjectId mockeado
        BsonObjectId bsonObjectId = new BsonObjectId(testId);
        when(insertResultMock.getInsertedId()).thenReturn(bsonObjectId);
        
        // When
        boolean resultado = usuarioDAO.agregarUsuario(usuarioTest);
        
        // Then
        assertTrue(resultado);
        verify(collectionMock).insertOne(any(Document.class));
    }
    
    @Test
    @DisplayName("Agregar usuario con email duplicado - Mock")
    void testAgregarUsuarioEmailDuplicadoMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(testDocument); // Email ya existe
        
        // When
        boolean resultado = usuarioDAO.agregarUsuario(usuarioTest);
        
        // Then
        assertFalse(resultado);
        verify(collectionMock, never()).insertOne(any(Document.class));
    }
    
    @Test
    @DisplayName("Actualizar usuario exitoso - Mock")
    void testActualizarUsuarioExitosoMock() {
        // Given
        when(collectionMock.updateOne(any(Bson.class), any(Document.class)))
            .thenReturn(updateResultMock);
        when(updateResultMock.getModifiedCount()).thenReturn(1L);
        
        // When
        boolean resultado = usuarioDAO.actualizarUsuario(usuarioTest);
        
        // Then
        assertTrue(resultado);
        verify(collectionMock).updateOne(any(Bson.class), any(Document.class));
    }
    
    @Test
    @DisplayName("Actualizar usuario sin cambios - Mock")
    void testActualizarUsuarioSinCambiosMock() {
        // Given
        when(collectionMock.updateOne(any(Bson.class), any(Document.class)))
            .thenReturn(updateResultMock);
        when(updateResultMock.getModifiedCount()).thenReturn(0L);
        
        // When
        boolean resultado = usuarioDAO.actualizarUsuario(usuarioTest);
        
        // Then
        assertFalse(resultado);
    }
    
    @Test
    @DisplayName("Eliminar usuario exitoso - Mock")
    void testEliminarUsuarioExitosoMock() {
        // Given
        when(collectionMock.deleteOne(any(Bson.class))).thenReturn(deleteResultMock);
        when(deleteResultMock.getDeletedCount()).thenReturn(1L);
        
        // When
        boolean resultado = usuarioDAO.eliminarUsuario(testId);
        
        // Then
        assertTrue(resultado);
        verify(collectionMock).deleteOne(any(Bson.class));
    }
    
    @Test
    @DisplayName("Obtener usuario por ID - Mock")
    void testGetUsuarioByIdMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(testDocument);
        
        // When
        Usuario usuario = usuarioDAO.getUsuarioById(testId);
        
        // Then
        assertNotNull(usuario);
        assertEquals("Test Mock", usuario.getNombre());
        assertEquals("test.mock@hospital.com", usuario.getEmail());
        
        verify(collectionMock).find(any(Bson.class));
    }
    
    @Test
    @DisplayName("Obtener usuario por email - Mock")
    void testGetUsuarioByEmailMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(testDocument);
        
        // When
        Usuario usuario = usuarioDAO.getUsuarioByEmail("test.mock@hospital.com");
        
        // Then
        assertNotNull(usuario);
        assertEquals(testId, usuario.getId());
        assertEquals("Test Mock", usuario.getNombre());
        
        verify(collectionMock).find(any(Bson.class));
    }
    
    @Test
    @DisplayName("Estadísticas - Mock")
    void testEstadisticasMock() {
        // Given
        when(collectionMock.countDocuments()).thenReturn(10L);
        when(collectionMock.countDocuments(any(Bson.class))).thenReturn(5L, 3L, 2L);
        
        // When
        int total = usuarioDAO.getTotalUsuarios();
        int activos = usuarioDAO.getUsuariosActivos();
        int doctores = usuarioDAO.getTotalDoctores();
        int pacientes = usuarioDAO.getTotalPacientes();
        
        // Then
        assertEquals(10, total);
        assertEquals(5, activos);
        assertEquals(3, doctores);
        assertEquals(2, pacientes);
        
        verify(collectionMock).countDocuments();
        verify(collectionMock, times(3)).countDocuments(any(Bson.class));
    }
    
    @Test
    @DisplayName("Filtrar usuarios por rol - Mock")
    void testGetUsuariosPorRolMock() {
        // Given
        Document docDoctor = new Document("_id", new ObjectId())
            .append("nombre", "Doctor Test")
            .append("email", "doctor@test.com")
            .append("telefono", "+34 600 111 111")
            .append("rol", "Doctor")
            .append("estado", "🟢 Activio")
            .append("ultimo_acceso", "01/01/2026");
        
        when(cursorMock.hasNext()).thenReturn(true, false);
        when(cursorMock.next()).thenReturn(docDoctor);
        when(findIterableMock.iterator()).thenReturn(cursorMock);
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        
        // When
        List<Usuario> doctores = usuarioDAO.getUsuariosPorRol("Doctor");
        
        // Then
        assertNotNull(doctores);
        assertEquals(1, doctores.size());
        assertEquals("Doctor", doctores.get(0).getRol());
        
        verify(collectionMock).find(any(Bson.class));
    }
    
    @Test
    @DisplayName("Manejo de excepciones - Mock")
    void testManejoExcepcionesMock() {
        // Given
        when(collectionMock.find()).thenThrow(new RuntimeException("Error de conexión"));
        
        // When
        List<Usuario> usuarios = usuarioDAO.getAllUsuarios();
        
        // Then
        assertNotNull(usuarios);
        assertTrue(usuarios.isEmpty(), "Debe retornar lista vacía en caso de error");
    }
    
    @Test
    @DisplayName("Usuario no encontrado por ID - Mock")
    void testUsuarioNoEncontradoPorIdMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(null);
        
        // When
        Usuario usuario = usuarioDAO.getUsuarioById(new ObjectId());
        
        // Then
        assertNull(usuario);
    }
    
    @Test
    @DisplayName("Usuario no encontrado por email - Mock")
    void testUsuarioNoEncontradoPorEmailMock() {
        // Given
        when(collectionMock.find(any(Bson.class))).thenReturn(findIterableMock);
        when(findIterableMock.first()).thenReturn(null);
        
        // When
        Usuario usuario = usuarioDAO.getUsuarioByEmail("noexiste@test.com");
        
        // Then
        assertNull(usuario);
    }
}