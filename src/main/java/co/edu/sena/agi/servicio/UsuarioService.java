package co.edu.sena.agi.servicio;

import co.edu.sena.agi.dto.UsuarioFormulario;
import co.edu.sena.agi.excepcion.DatoDuplicadoException;
import co.edu.sena.agi.excepcion.OperacionNoPermitidaException;
import co.edu.sena.agi.excepcion.RecursoNoEncontradoException;
import co.edu.sena.agi.modelo.RolUsuario;
import co.edu.sena.agi.modelo.Usuario;
import co.edu.sena.agi.repositorio.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del módulo de usuarios: registro, consulta, actualización,
 * eliminación e inicio de sesión.
 * <p>
 * Los controladores no acceden al repositorio directamente; pasan por este
 * servicio, que valida los datos únicos y cifra la contraseña antes de guardar.
 * {@code @Transactional} hace que cada operación se ejecute en una transacción.
 * </p>
 * <p>
 * Versión 6.0: métodos de administración para el servicio web de usuarios, que permiten
 * elegir el rol y protegen a AGI de quedarse sin administradores.
 * </p>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ContrasenaService contrasenaService;

    /**
     * Spring entrega las dependencias por el constructor (inyección de dependencias).
     *
     * @param usuarioRepository acceso a la tabla usuario
     * @param contrasenaService cifrado de contraseñas
     */
    public UsuarioService(UsuarioRepository usuarioRepository, ContrasenaService contrasenaService) {
        this.usuarioRepository = usuarioRepository;
        this.contrasenaService = contrasenaService;
    }

    /**
     * @return todos los usuarios ordenados por id
     */
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAllByOrderByIdUsuarioAsc();
    }

    /**
     * Busca un usuario por su id sin lanzar error si no existe (para la búsqueda del listado).
     *
     * @param idUsuario id que escribió la persona
     * @return el usuario, o vacío si no existe
     */
    public Optional<Usuario> buscarUsuarioOpcional(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    /**
     * Busca un usuario que debe existir (para editar o eliminar).
     *
     * @param idUsuario id del usuario
     * @return el usuario encontrado
     * @throws RecursoNoEncontradoException si no hay un usuario con ese id
     */
    public Usuario buscarUsuarioPorId(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el id " + idUsuario + "."));
    }

    /**
     * @return cantidad de usuarios registrados (para el panel)
     */
    public long contarUsuarios() {
        return usuarioRepository.count();
    }

    /**
     * Registra un usuario nuevo con la contraseña cifrada en BCrypt.
     * Es el registro público (formulario web y servicio web de registro): la cuenta siempre
     * queda con el rol "usuario", aunque el JSON traiga otro rol.
     *
     * @param formulario datos ya validados del formulario
     * @return usuario guardado, con el id que asignó MySQL
     * @throws DatoDuplicadoException si la cédula o el correo ya existen
     */
    @Transactional
    public Usuario registrarUsuario(UsuarioFormulario formulario) {
        return guardarUsuarioNuevo(formulario, RolUsuario.USUARIO);
    }

    /**
     * Registra un usuario desde el servicio web de administración, con el rol que se indique.
     *
     * @param formulario datos ya validados; si no trae rol, se usa "usuario"
     * @return usuario guardado
     * @throws DatoDuplicadoException si la cédula o el correo ya existen
     */
    @Transactional
    public Usuario registrarUsuarioAdministrado(UsuarioFormulario formulario) {
        String rol = formulario.getRol() == null ? RolUsuario.USUARIO : formulario.getRol();
        return guardarUsuarioNuevo(formulario, rol);
    }

    /**
     * Actualiza un usuario desde el servicio web de administración. Además de los datos,
     * puede cambiar el rol, con dos reglas:
     * <ul>
     *   <li>Quien está conectado no puede quitarse a sí mismo el rol de administrador.</li>
     *   <li>AGI no puede quedarse sin ningún administrador.</li>
     * </ul>
     *
     * @param idUsuario          id del usuario que se edita
     * @param formulario         datos ya validados; si no trae rol, se conserva el actual
     * @param idUsuarioConectado id de quien hace el cambio (sale de la sesión)
     * @return usuario actualizado
     * @throws OperacionNoPermitidaException si el cambio de rol rompe una de las reglas
     */
    @Transactional
    public Usuario actualizarUsuarioAdministrado(Integer idUsuario, UsuarioFormulario formulario,
                                                 Integer idUsuarioConectado) {
        Usuario usuario = buscarUsuarioPorId(idUsuario);
        String rolNuevo = formulario.getRol();
        boolean pierdeAdministracion = usuario.esAdministrador() && RolUsuario.USUARIO.equals(rolNuevo);
        if (pierdeAdministracion) {
            if (idUsuario.equals(idUsuarioConectado)) {
                throw new OperacionNoPermitidaException("No puede quitarse a sí mismo el rol de administrador.");
            }
            if (usuarioRepository.countByRol(RolUsuario.ADMINISTRADOR) <= 1) {
                throw new OperacionNoPermitidaException("AGI debe tener al menos un administrador.");
            }
        }

        Usuario actualizado = actualizarUsuario(idUsuario, formulario);
        if (rolNuevo != null) {
            actualizado.setRol(rolNuevo);
            actualizado = usuarioRepository.save(actualizado);
        }
        return actualizado;
    }

    /**
     * Elimina un usuario desde el servicio web de administración. A diferencia de la página
     * web, la API no deja que el administrador conectado borre su propia cuenta.
     *
     * @param idUsuario          id del usuario que se elimina
     * @param idUsuarioConectado id de quien hace la petición
     * @throws OperacionNoPermitidaException si intenta eliminar su propia cuenta
     */
    @Transactional
    public void eliminarUsuarioAdministrado(Integer idUsuario, Integer idUsuarioConectado) {
        if (idUsuario.equals(idUsuarioConectado)) {
            throw new OperacionNoPermitidaException(
                    "No puede eliminar la cuenta con la que inició sesión.");
        }
        eliminarUsuario(idUsuario);
    }

    /**
     * Actualiza los datos de un usuario. Si la contraseña viene vacía se conserva la actual.
     *
     * @param idUsuario  id del usuario que se edita
     * @param formulario datos ya validados del formulario
     * @return usuario actualizado
     */
    @Transactional
    public Usuario actualizarUsuario(Integer idUsuario, UsuarioFormulario formulario) {
        Usuario usuario = buscarUsuarioPorId(idUsuario);
        // Se valida antes de modificar la entidad, para no enviar cambios a medias
        validarDatosUnicos(formulario, idUsuario);

        copiarDatos(formulario, usuario);
        if (formulario.tieneContrasena()) {
            usuario.setContrasena(contrasenaService.cifrarContrasena(formulario.getContrasena()));
        }
        return usuarioRepository.save(usuario);
    }

    /**
     * Elimina un usuario. Sus registros de progreso se borran en cascada (ON DELETE CASCADE).
     *
     * @param idUsuario id del usuario
     */
    @Transactional
    public void eliminarUsuario(Integer idUsuario) {
        Usuario usuario = buscarUsuarioPorId(idUsuario);
        usuarioRepository.delete(usuario);
    }

    /**
     * Verifica el correo y la contraseña para iniciar sesión.
     *
     * @param correo     correo escrito en el formulario
     * @param contrasena contraseña escrita en el formulario
     * @return el usuario si las credenciales son correctas; vacío en caso contrario
     */
    @Transactional
    public Optional<Usuario> autenticarUsuario(String correo, String contrasena) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByCorreo(normalizarCorreo(correo));
        if (usuarioEncontrado.isEmpty()
                || !contrasenaService.verificarContrasena(contrasena, usuarioEncontrado.get().getContrasena())) {
            return Optional.empty();
        }

        Usuario usuario = usuarioEncontrado.get();
        // Las cuentas de la versión 2.0 tenían SHA-256: al entrar se actualizan a BCrypt
        if (contrasenaService.esHashAnterior(usuario.getContrasena())) {
            usuario.setContrasena(contrasenaService.cifrarContrasena(contrasena));
            usuarioRepository.save(usuario);
        }
        return Optional.of(usuario);
    }

    /** Valida los datos únicos, cifra la contraseña y guarda la cuenta con el rol indicado. */
    private Usuario guardarUsuarioNuevo(UsuarioFormulario formulario, String rol) {
        validarDatosUnicos(formulario, null);

        Usuario usuario = new Usuario();
        copiarDatos(formulario, usuario);
        usuario.setRol(rol);
        usuario.setContrasena(contrasenaService.cifrarContrasena(formulario.getContrasena()));
        return usuarioRepository.save(usuario);
    }

    /** Revisa que la cédula y el correo no pertenezcan a otra cuenta. */
    private void validarDatosUnicos(UsuarioFormulario formulario, Integer idUsuarioEditado) {
        String cedula = formulario.getCedula().trim();
        String correo = normalizarCorreo(formulario.getCorreo());
        boolean esRegistro = idUsuarioEditado == null;

        boolean cedulaRepetida = esRegistro
                ? usuarioRepository.existsByCedula(cedula)
                : usuarioRepository.existsByCedulaAndIdUsuarioNot(cedula, idUsuarioEditado);
        if (cedulaRepetida) {
            throw new DatoDuplicadoException("cedula", "Ya existe un usuario registrado con esa cédula.");
        }

        boolean correoRepetido = esRegistro
                ? usuarioRepository.existsByCorreo(correo)
                : usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, idUsuarioEditado);
        if (correoRepetido) {
            throw new DatoDuplicadoException("correo", "Ya existe un usuario registrado con ese correo.");
        }
    }

    /** Pasa los datos del formulario a la entidad, sin espacios sobrantes. */
    private void copiarDatos(UsuarioFormulario formulario, Usuario usuario) {
        usuario.setNombres(formulario.getNombres().trim());
        usuario.setApellidos(formulario.getApellidos().trim());
        usuario.setCedula(formulario.getCedula().trim());
        usuario.setCorreo(normalizarCorreo(formulario.getCorreo()));
        usuario.setFechaNacimiento(formulario.getFechaNacimiento());
    }

    /** El correo se guarda siempre en minúsculas para que el inicio de sesión no dependa de ellas. */
    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }
}
