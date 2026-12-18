package ad07tareaevaluativa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

import ad07tareaevaluativa.dto.RecetaDTO;
import ad07tareaevaluativa.model.Receta;
import ad07tareaevaluativa.repository.RecetaRepository;

@RestController
@RequestMapping("/api/recetas")
public class RecetaRestController {

    private final RecetaRepository recetaRepository;

    public RecetaRestController(RecetaRepository recetaRepository) {
        this.recetaRepository = recetaRepository;
    }

    // Obtener todas las recetas
    @GetMapping
    public ResponseEntity<List<RecetaDTO>> listarRecetas() {

        List<RecetaDTO> recetas = recetaRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(recetas);
    }

    // Obtener una receta por ID
    @GetMapping("/{id}")
    public ResponseEntity<RecetaDTO> obtenerReceta(
            @PathVariable Long id) {

        return recetaRepository.findById(id)
                .map(receta -> ResponseEntity.ok(convertirDTO(receta)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear una receta
    @PostMapping
    public ResponseEntity<RecetaDTO> crearReceta(
            @Valid @RequestBody RecetaDTO dto) {

        Receta receta = new Receta();

        receta.setNombre(dto.getNombre());
        receta.setDescripcion(dto.getDescripcion());
        receta.setCategoria(dto.getCategoria());

        Receta guardada = recetaRepository.save(receta);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(guardada.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(convertirDTO(guardada));
    }

    // Modificar una receta
    @PutMapping("/{id}")
    public ResponseEntity<RecetaDTO> actualizarReceta(
            @PathVariable Long id,
            @Valid @RequestBody RecetaDTO dto) {

        return recetaRepository.findById(id)
                .map(receta -> {

                    receta.setNombre(dto.getNombre());
                    receta.setDescripcion(dto.getDescripcion());
                    receta.setCategoria(dto.getCategoria());

                    Receta actualizada = recetaRepository.save(receta);

                    return ResponseEntity.ok(convertirDTO(actualizada));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar una receta
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarReceta(
            @PathVariable Long id) {

        return recetaRepository.findById(id)
                .map(receta -> {
                    recetaRepository.delete(receta);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Convertir una entidad en DTO
    private RecetaDTO convertirDTO(Receta receta) {

        RecetaDTO dto = new RecetaDTO();

        dto.setId(receta.getId());
        dto.setNombre(receta.getNombre());
        dto.setDescripcion(receta.getDescripcion());
        dto.setCategoria(receta.getCategoria());

        return dto;
    }
}