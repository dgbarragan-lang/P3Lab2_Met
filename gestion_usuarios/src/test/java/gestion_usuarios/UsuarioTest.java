package gestion_usuarios;
import Model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas para la clase Usuario")
class UsuarioTest {
    
    @Test
    @DisplayName("Crear usuario con constructor vacío")
    void testConstructorVacio() {
        Usuario usuario = new Usuario();
        assertNotNull(usuario);
        assertNull(usuario.getId());
        assertNull(usuario.getNombre());
        assertNull(usuario.getEmail());
    }
    
    @Test
    @DisplayName("Crear usuario con parámetros")
    void testConstructorConParametros() {
        // Given
        String nombre = "Juan Pérez";
        String email = "juan@test.com";
        String telefono = "+34 600 123 456";
        Rol rol = Rol.DOCTOR;
        Estado estado = Estado.ACTIVO;
        
        // When
        Usuario usuario = new Usuario(nombre, email, telefono, rol, estado);
        
        // Then
        assertEquals(nombre, usuario.getNombre());
        assertEquals(email, usuario.getEmail());
        assertEquals(telefono, usuario.getTelefono());
        assertEquals("Doctor", usuario.getRol());
        assertEquals("🟢 Activio", usuario.getEstado());
        assertNotNull(usuario.getUltimoAcceso());
    }
    
    @ParameterizedTest
    @EnumSource(Rol.class)
    @DisplayName("Probar todos los roles")
    void testTodosLosRoles(Rol rol) {
        Usuario usuario = new Usuario("Test", "test@test.com", "+34 600 000 000", rol, Estado.ACTIVO);
        assertEquals(rol.getDescripcion(), usuario.getRol());
        assertEquals(rol, usuario.getRolEnum());
    }
    
    @ParameterizedTest
    @EnumSource(Estado.class)
    @DisplayName("Probar todos los estados")
    void testTodosLosEstados(Estado estado) {
        Usuario usuario = new Usuario("Test", "test@test.com", "+34 600 000 000", Rol.PACIENTE, estado);
        assertEquals(estado.getDescripcion(), usuario.getEstado());
        assertEquals(estado, usuario.getEstadoEnum());
    }
    
    @Test
    @DisplayName("Test setters y getters")
    void testSettersYGetters() {
        Usuario usuario = new Usuario();
        
        usuario.setNombre("María García");
        usuario.setEmail("maria@test.com");
        usuario.setTelefono("+34 600 999 999");
        usuario.setRol("Personal");
        usuario.setEstado("🟢 Activio");
        usuario.setUltimoAcceso("15/01/2026");
        
        assertEquals("María García", usuario.getNombre());
        assertEquals("maria@test.com", usuario.getEmail());
        assertEquals("+34 600 999 999", usuario.getTelefono());
        assertEquals("Personal", usuario.getRol());
        assertEquals("🟢 Activio", usuario.getEstado());
        assertEquals("15/01/2026", usuario.getUltimoAcceso());
    }
    
    @Test
    @DisplayName("Test toString()")
    void testToString() {
        Usuario usuario = new Usuario("Carlos López", "carlos@test.com", "+34 600 111 222", 
                                     Rol.PACIENTE, Estado.ACTIVO);
        String resultado = usuario.toString();
        assertTrue(resultado.contains("Carlos López"));
        assertTrue(resultado.contains("carlos@test.com"));
    }
    
    @ParameterizedTest
    @CsvSource({
        "Doctor, Doctor",
        "Paciente, Paciente", 
        "Administrador, Administrador",
        "Personal, Personal"
    })
    @DisplayName("Test fromString para Rol")
    void testRolFromString(String input, Rol expected) {
        assertEquals(expected, Rol.fromString(input));
    }
    
    @Test
    @DisplayName("Test fromString para Rol desconocido")
    void testRolFromStringDesconocido() {
        assertEquals(Rol.PACIENTE, Rol.fromString("RolDesconocido"));
    }
    
    @ParameterizedTest
    @CsvSource({
        "🟢 Activio, ACTIVO",
        "🔴 Inactivio, INACTIVO"
    })
    @DisplayName("Test fromString para Estado")
    void testEstadoFromString(String input, Estado expected) {
        assertEquals(expected, Estado.fromString(input));
    }
    
    @Test
    @DisplayName("Test fromString para Estado desconocido")
    void testEstadoFromStringDesconocido() {
        assertEquals(Estado.ACTIVO, Estado.fromString("EstadoDesconocido"));
    }
}