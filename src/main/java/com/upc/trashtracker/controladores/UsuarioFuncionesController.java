package com.upc.trashtracker.controladores;
import com.upc.trashtracker.dto.*;
import com.upc.trashtracker.servicios.UsuarioService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
@RestController
@RequestMapping("/api/usuario")
@PreAuthorize("hasAnyRole('CIUDADANO', 'ADMINISTRADOR')")
public class UsuarioFuncionesController {
    private final UsuarioService usuarios;
    public UsuarioFuncionesController(UsuarioService usuarios) { this.usuarios = usuarios; }
    @PutMapping(value = "/yo/perfil", consumes = "multipart/form-data")
    public com.upc.trashtracker.dto.respuesta.UsuarioRespuesta actualizarPerfil(
            @RequestParam String nombre, @RequestParam String apodo,
            @RequestParam String idiomaPreferido,
            @RequestParam(required = false) org.springframework.web.multipart.MultipartFile foto) {
        return com.upc.trashtracker.dto.respuesta.UsuarioRespuesta.de(
                usuarios.actualizarMiPerfil(nombre, apodo, idiomaPreferido, foto));
    }
    @GetMapping("/{id}/estadisticas")
    public UsuarioEstadisticasDTO estadisticas(@PathVariable Long id) { return usuarios.obtenerEstadisticas(id); }
    @PostMapping("/actualizar-nivel/{id}")
    public NivelUsuarioDTO nivel(@PathVariable Long id) { return usuarios.actualizarNivel(id); }
    @GetMapping("/ver-ranking-usuario")
    public List<RankingUsuarioDTO> ranking() { return usuarios.obtenerRanking(); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCuenta(@PathVariable Long id) {
        usuarios.eliminarCuenta(id);
        return ResponseEntity.noContent().build();
    }
}
