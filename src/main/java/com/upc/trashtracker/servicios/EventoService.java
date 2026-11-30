package com.upc.trashtracker.servicios;

import com.upc.trashtracker.dto.EventoDTO;
import com.upc.trashtracker.entidades.Evento;
import com.upc.trashtracker.entidades.Grupo;
import com.upc.trashtracker.entidades.Usuario;
import com.upc.trashtracker.repositorio.EventoRepository;
import com.upc.trashtracker.repositorio.GrupoRepository;
import com.upc.trashtracker.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private AvisoEventoService avisos;

    @Transactional
    public Evento guardar(EventoDTO eventoDTO) {
        exigirHora(eventoDTO);
        Evento evento = new Evento();
        evento.setFecha(eventoDTO.getFecha());
        evento.setHora(eventoDTO.getHora());
        evento.setUbicacion(eventoDTO.getUbicacion());

        if (eventoDTO.getGrupoId() != null) {
            Grupo grupo = grupoRepository.findById(eventoDTO.getGrupoId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Grupo no encontrado con ID: " + eventoDTO.getGrupoId()));
            evento.setGrupo(grupo);
        }
        if (eventoDTO.getOrganizadorId() != null) {
            Usuario organizador = usuarioRepository.findById(eventoDTO.getOrganizadorId())
                    .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado con ID: " + eventoDTO.getOrganizadorId()));
            evento.setOrganizador(organizador);
        }
        if (evento.getFecha() == null || evento.getUbicacion() == null || evento.getUbicacion().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Fecha y ubicación del evento obligatorias.");
        }
        Evento guardado = eventoRepository.saveAndFlush(evento);
        avisos.generar(guardado.getIdEvento());
        return guardado;
    }

    public List<Evento> listarTodos() {
        return eventoRepository.findAll();
    }

    public Optional<Evento> buscarPorId(Long id) {
        return eventoRepository.findById(id);
    }

    @Transactional
    public Evento actualizar(Long id, EventoDTO eventoDTO) {
        exigirHora(eventoDTO);
        return eventoRepository.findById(id).map(existente -> {
            existente.setFecha(eventoDTO.getFecha());
            existente.setHora(eventoDTO.getHora());
            existente.setUbicacion(eventoDTO.getUbicacion());
            if (eventoDTO.getGrupoId() != null) {
                Grupo grupo = grupoRepository.findById(eventoDTO.getGrupoId())
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Grupo no encontrado con ID: " + eventoDTO.getGrupoId()));
                existente.setGrupo(grupo);
            }
            if (eventoDTO.getOrganizadorId() != null) {
                Usuario organizador = usuarioRepository.findById(eventoDTO.getOrganizadorId())
                        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado con ID: " + eventoDTO.getOrganizadorId()));
                existente.setOrganizador(organizador);
            }
            return eventoRepository.save(existente);
        }).orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Evento no encontrado con ID: " + id));
    }

    @Transactional
    public void eliminar(Long id) {
        eventoRepository.deleteById(id);
    }

    private void exigirHora(EventoDTO dto) {
        if (dto.getHora() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "La hora del evento es obligatoria.");
        }
    }
}
