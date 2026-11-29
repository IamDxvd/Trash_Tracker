package com.upc.trashtracker.servicios;

import com.upc.trashtracker.dto.NivelUsuarioDTO;
import com.upc.trashtracker.dto.RankingUsuarioDTO;
import com.upc.trashtracker.dto.RecuperarContrasenaDTO;
import com.upc.trashtracker.dto.UbicacionDTO;
import com.upc.trashtracker.dto.UsuarioEstadisticasDTO;
import java.util.ArrayList;
import java.util.stream.Collectors;
import com.upc.trashtracker.entidades.Usuario;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;


@Service
@Slf4j
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.upc.trashtracker.repositorio.AsistenciaEventoRepository asistencias;
    @Autowired
    private com.upc.trashtracker.repositorio.ReporteRepository reportesEstadisticas;

    @Autowired
    private com.upc.trashtracker.security.services.AccesoIntegracion accesoPerfil;
    @Autowired
    private FotoComunidadStorage fotosPerfil;

    @Transactional
    public Usuario actualizarMiPerfil(String nombre, String apodo, String idioma,
            org.springframework.web.multipart.MultipartFile foto) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 80
                || apodo == null || apodo.strip().length() > 40
                || !("es".equals(idioma) || "en".equals(idioma))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Nombre, apodo o idioma no valido");
        }
        Usuario usuario = usuarioRepository.buscarParaActualizar(accesoPerfil.usuarioActualId())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuario.setNombre(nombre.strip());
        usuario.setApodo(apodo.strip());
        usuario.setIdiomaPreferido(idioma);
        if (foto != null) {
            String anterior = usuario.getFotoPerfil();
            usuario.setFotoPerfil(fotosPerfil.guardarFoto(foto));
            fotosPerfil.borrarAlConfirmar(anterior);
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario guardar(Usuario usuario) {
        usuario.setContrasenaHash(encriptar(usuario.getContrasenaHash()));
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Transactional
    public Usuario actualizarPerfil(Long id, String nombre, String idiomaPreferido) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("No existe el usuario " + id));
        if (nombre != null && !nombre.isBlank()) u.setNombre(nombre);
        if (idiomaPreferido != null) u.setIdiomaPreferido(idiomaPreferido);
        return usuarioRepository.save(u);
    }

    @Autowired
    private com.upc.trashtracker.repositorio.GrupoRepository grupoRepository;

    @Autowired
    private com.upc.trashtracker.repositorio.EventoRepository eventoRepository;

    @Autowired
    private com.upc.trashtracker.repositorio.MiembroGrupoRepository miembroGrupoRepository;

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("No existe el usuario " + id));
        borrarConservandoComunidad(usuario);
    }

    /**
     * Antes, borrar un usuario borraba en cascada sus grupos (con todos los miembros) y sus eventos.
     * Ahora cada grupo pasa a otro miembro (prioridad: organizador, moderador, miembro) y sus eventos
     * pasan al nuevo responsable. Solo se borra un grupo si no le queda ningun miembro.
     */
    private void borrarConservandoComunidad(Usuario usuario) {
        Long id = usuario.getIdUsuario();
        for (com.upc.trashtracker.entidades.Grupo grupo : grupoRepository.findByCreadorIdUsuario(id)) {
            java.util.Optional<com.upc.trashtracker.entidades.MiembroGrupo> sucesor =
                    miembroGrupoRepository.findByGrupoIdGrupo(grupo.getIdGrupo()).stream()
                            .filter(m -> m.getUsuario() != null && !id.equals(m.getUsuario().getIdUsuario()))
                            .min(java.util.Comparator.comparingInt(m -> prioridadRol(m.getRolEnGrupo())));
            if (sucesor.isPresent()) {
                com.upc.trashtracker.entidades.MiembroGrupo nuevo = sucesor.get();
                nuevo.setRolEnGrupo(GrupoComunidadService.ROL_ORGANIZADOR);
                grupo.setCreador(nuevo.getUsuario());
                grupoRepository.save(grupo);
            } else {
                grupoRepository.delete(grupo);
            }
        }
        grupoRepository.flush();
        for (com.upc.trashtracker.entidades.Evento evento : eventoRepository.findByOrganizadorIdUsuario(id)) {
            Usuario reemplazo = evento.getGrupo() != null ? evento.getGrupo().getCreador() : null;
            evento.setOrganizador(reemplazo != null && !id.equals(reemplazo.getIdUsuario()) ? reemplazo : null);
            eventoRepository.save(evento);
        }
        eventoRepository.flush();
        usuario.getGruposCreados().clear();
        usuario.getEventosOrganizados().clear();
        usuarioRepository.delete(usuario);
    }

    private static int prioridadRol(String rol) {
        if (GrupoComunidadService.ROL_ORGANIZADOR.equals(rol)) return 0;
        if (GrupoComunidadService.ROL_MODERADOR.equals(rol)) return 1;
        return 2;
    }

    // Si ya viene en BCrypt se deja igual; si es texto plano se encripta
    private String encriptar(String contrasena) {
        if (contrasena == null || contrasena.matches("^\\$2[aby]\\$\\d{2}\\$.{53}$")) {
            return contrasena;
        }
        return passwordEncoder.encode(contrasena);
    }

    // Funciones adicionales integradas del backend unificado.
    @org.springframework.security.access.prepost.PreAuthorize("@accesoIntegracion.esPropietario(#idUsuario)")
    @Transactional(readOnly = true)
    public UsuarioEstadisticasDTO obtenerEstadisticas(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        int totalReportes = Math.toIntExact(reportesEstadisticas.countByUsuarioIdUsuario(idUsuario));
        int totalEventos = Math.toIntExact(asistencias.contarAsistenciasReales(idUsuario, java.time.LocalDate.now()));

        return new UsuarioEstadisticasDTO(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getPuntosTotales() == null ? 0 : usuario.getPuntosTotales(),
                usuario.getNivel() == null ? 1 : usuario.getNivel(),
                totalReportes,
                totalEventos
        );
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@accesoIntegracion.esPropietario(#idUsuario)")
    public NivelUsuarioDTO actualizarNivel(Long idUsuario) {
        Usuario usuario = usuarioRepository.buscarParaActualizar(idUsuario)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + idUsuario));

        int puntos = usuario.getPuntosTotales() != null ? usuario.getPuntosTotales() : 0;
        int nuevoNivel = calcularNivelPorPuntos(puntos);

        usuario.setNivel(nuevoNivel);
        usuarioRepository.save(usuario);

        NivelUsuarioDTO response = new NivelUsuarioDTO();
        response.setIdUsuario(usuario.getIdUsuario());
        response.setNombre(usuario.getNombre());
        response.setPuntosTotales(puntos);
        response.setNivelActual(nuevoNivel);
        response.setRangoNombre(obtenerNombreRango(nuevoNivel));
        response.setPuntosSiguienteNivel(obtenerPuntosSiguienteNivel(nuevoNivel));

        return response;
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
    public List<RankingUsuarioDTO> obtenerRanking() {
        List<Usuario> usuariosOrdenados = usuarioRepository.findAllByOrderByPuntosTotalesDesc();
        List<RankingUsuarioDTO> rankingList = new ArrayList<>();

        int posicion = 1;
        for (Usuario u : usuariosOrdenados) {
            RankingUsuarioDTO dto = new RankingUsuarioDTO();
            dto.setPosicion(posicion++);
            dto.setIdUsuario(u.getIdUsuario());
            dto.setNombre(u.getNombre());
            dto.setPuntosTotales(u.getPuntosTotales() != null ? u.getPuntosTotales() : 0);
            dto.setNivel(u.getNivel() != null ? u.getNivel() : 1);
            rankingList.add(dto);
        }

        return rankingList;
    }

    public int calcularNivelPorPuntos(int puntos) {
        if (puntos < 100) return 1;       // Nivel 1: Principiante
        if (puntos < 300) return 2;       // Nivel 2: Eco-Activista
        if (puntos < 600) return 3;       // Nivel 3: Protector Verde
        if (puntos < 1000) return 4;      // Nivel 4: Guardián Ambiental
        return 5;                          // Nivel 5: Héroe Reciclador
    }

    private String obtenerNombreRango(int nivel) {
        return switch (nivel) {
            case 1 -> "Principiante Eco";
            case 2 -> "Eco-Activista";
            case 3 -> "Protector Verde";
            case 4 -> "Guardián Ambiental";
            default -> "Héroe Reciclador";
        };
    }

    private Integer obtenerPuntosSiguienteNivel(int nivel) {
        return switch (nivel) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            case 4 -> 1000;
            default -> 0; // Nivel máximo alcanzado
        };
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("@accesoIntegracion.esPropietario(#idUsuario)")
    public void eliminarCuenta(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        borrarConservandoComunidad(usuario);
    }
}
