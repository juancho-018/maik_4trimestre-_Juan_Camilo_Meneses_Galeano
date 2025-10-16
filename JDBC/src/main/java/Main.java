// JUAN CAMILO MENESES GALEANO 3144615



import java.util.Scanner;
import model.Usuario;
import repository.UsuarioRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import db.Conexion;

public class Main {
    public static void main(String[] args) {
        Connection connection = Conexion.obtenerConexion();
        boolean encontrado = false;

        if (connection != null) {
            UsuarioRepository usuarioRepository = new UsuarioRepository(connection);

            // Mostrar lista actual de usuarios
            System.out.println("Usuarios actuales:");
            List<Usuario> usuarios = usuarioRepository.listarUsuarios();
            for (Usuario u : usuarios) {
                System.out.println(u);
            }

            Scanner scanner = new Scanner(System.in);

            // Insertar nuevo usuario
            System.out.print("\nIngrese nombre: ");
            String nombre = scanner.nextLine();

            System.out.print("Ingrese correo: ");
            String email = scanner.nextLine();

            Usuario nuevoUsuario = new Usuario(nombre, email);
            usuarioRepository.insertarUsuario(nuevoUsuario);

            System.out.println("\nLista de usuarios actualizada:");
            usuarios = usuarioRepository.listarUsuarios();
            for (Usuario u : usuarios) {
                System.out.println(u);
            }

            // Buscar usuario por ID
            System.out.print("\nIngrese el ID del usuario que desea buscar: ");
            int id = scanner.nextInt();
            scanner.nextLine(); 

            try {
                String sql = "SELECT * FROM usuarios WHERE id = ?";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                System.out.println("\nResultado de la búsqueda:");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("id"));
                    System.out.println("Nombre: " + rs.getString("nombre"));
                    System.out.println("Email: " + rs.getString("email"));
                    encontrado = true;
                }

                if (!encontrado) {
                    System.out.println("No se encontró ningún usuario con ese ID.");
                }
            } catch (SQLException e) {
                System.out.println("Error al realizar la búsqueda: " + e.getMessage());
            }

            // ACTUALIZAR usuario por ID
            System.out.print("\nIngrese el ID del usuario que desea actualizar: ");
            int idActualizar = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Ingrese el nuevo nombre: ");
            String nuevoNombre = scanner.nextLine();

            System.out.print("Ingrese el nuevo correo: ");
            String nuevoEmail = scanner.nextLine();

            try {
                String UPDATE = "UPDATE usuarios SET nombre = ?, email = ? WHERE id = ?";
                PreparedStatement pstmt = connection.prepareStatement(UPDATE);
                pstmt.setString(1, nuevoNombre);
                pstmt.setString(2, nuevoEmail);
                pstmt.setInt(3, idActualizar);

                int filasAfectadas = pstmt.executeUpdate();

                if (filasAfectadas > 0) {
                    System.out.println("\nUsuario actualizado correctamente.");

                    System.out.println("\nLista de usuarios actualizada:");
                    usuarios = usuarioRepository.listarUsuarios();
                    for (Usuario u : usuarios) {
                        System.out.println(u);
                    }
                } else {
                    System.out.println("\nNo se encontró un usuario con ese ID.");
                }
            } catch (SQLException e) {
                System.out.println("Error al actualizar usuario: " + e.getMessage());
            }

            // ELIMINAR usuario
            System.out.print("\nIngrese el ID del usuario que desea eliminar: ");
            int idEliminar = scanner.nextInt();
            scanner.nextLine();

            try {
                String DELETE = "DELETE FROM usuarios WHERE id = ?";
                PreparedStatement pstmt = connection.prepareStatement(DELETE);
                pstmt.setInt(1, idEliminar);
                int filasEliminadas = pstmt.executeUpdate();

                if (filasEliminadas > 0) {
                    System.out.println("Usuario eliminado correctamente");

                    System.out.println("\nLista de usuarios actualizada:");
                    usuarios = usuarioRepository.listarUsuarios();
                    for (Usuario u : usuarios) {
                        System.out.println(u);
                    }
                } else {
                    System.out.println("No se encontró un usuario con ese ID.");
                }
            } catch (SQLException e) {
                System.out.println("Error al eliminar usuario: " + e.getMessage());
            }

            // Cerrar conexión
            try {
                connection.close();
                System.out.println("\nConexión cerrada correctamente.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }

            scanner.close();
        } else {
            System.out.println("No se pudo establecer la conexión.");
        }
    }
}
