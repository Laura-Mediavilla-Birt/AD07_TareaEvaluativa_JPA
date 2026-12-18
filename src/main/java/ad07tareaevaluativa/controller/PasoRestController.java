package ad07tareaevaluativa.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

import ad07tareaevaluativa.dto.PasoDTO;
import ad07tareaevaluativa.model.Paso;
import ad07tareaevaluativa.model.Receta;
import ad07tareaevaluativa.repository.PasoRepository;
import ad07tareaevaluativa.repository.RecetaRepository;

@RestController
@RequestMapping("/api/pasos")
public class PasoRestController {

    private final PasoRepository pasoRepository;
    private final RecetaRepository recetaRepository;

    public PasoRestController(
            PasoRepository pasoRepository,
            RecetaRepository recetaRepository) {

        this.pasoRepository = pasoRepository;
        this.recetaRepository = recetaRepository;
    }

    // Obtener todos los pasos
    @GetMapping
    public ResponseEntity<List<PasoDTO>> listarPasos() {

        List<PasoDTO> pasos = pasoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(pasos);
    }

    // Obtener un paso por ID
    @GetMapping("/{id}")
    public ResponseEntity<PasoDTO> obtenerPaso(
            @PathVariable Long id) {

        return pasoRepository.findById(id)
                .map(paso -> ResponseEntity.ok(convertirDTO(paso)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear un paso asociado a una receta existente
    @PostMapping
    public ResponseEntity<?> crearPaso(
            @Valid @RequestBody PasoDTO dto) {

        Receta receta = recetaRepository.findById(dto.getRecetaId())
                .orElse(null);

        if (receta == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", "La receta indicada no existe"
                    ));
        }

        Paso paso = new Paso();

        paso.setNumeroOrden(dto.getNumeroOrden());
        paso.setDescripcion(dto.getDescripcion());
        paso.setReceta(receta);

        Paso guardado = pasoRepository.save(paso);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(guardado.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(convertirDTO(guardado));
    }

    // Modificar un paso
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPaso(
            @PathVariable Long id,
            @Valid @RequestBody PasoDTO dto) {

        Paso paso = pasoRepository.findById(id)
                .orElse(null);

        if (paso == null) {
            return ResponseEntity.notFound().build();
        }

        Receta receta = recetaRepository.findById(dto.getRecetaId())
                .orElse(null);

        if (receta == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", "La receta indicada no existe"
                    ));
        }

        paso.setNumeroOrden(dto.getNumeroOrden());
        paso.setDescripcion(dto.getDescripcion());
        paso.setReceta(receta);

        Paso actualizado = pasoRepository.save(paso);

        return ResponseEntity.ok(convertirDTO(actualizado));
    }

    // Eliminar un paso
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPaso(
            @PathVariable Long id) {

        return pasoRepository.findById(id)
                .map(paso -> {
                    pasoRepository.delete(paso);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Convertir una entidad en DTO
    private PasoDTO convertirDTO(Paso paso) {

        PasoDTO dto = new PasoDTO();

        dto.setId(paso.getId());
        dto.setNumeroOrden(paso.getNumeroOrden());
        dto.setDescripcion(paso.getDescripcion());
        dto.setRecetaId(paso.getReceta().getId());

        return dto;
    }
}