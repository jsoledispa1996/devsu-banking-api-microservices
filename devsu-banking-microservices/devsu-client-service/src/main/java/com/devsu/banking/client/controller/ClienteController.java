package com.devsu.banking.client.controller;



import com.devsu.banking.client.dto.ClienteDto;
import com.devsu.banking.client.service.ClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }


    @PostMapping
    public ResponseEntity<ClienteDto> crearCliente(@Valid @RequestBody ClienteDto clienteDto) {
        ClienteDto clienteCreado = clienteService.crearCliente(clienteDto);
        return new ResponseEntity<>(clienteCreado, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDto> actualizarCliente(
            @PathVariable Long id,
            @Valid @RequestBody ClienteDto clienteDto) {
        ClienteDto clienteActualizado = clienteService.actualizarCliente(id, clienteDto);
        return ResponseEntity.ok(clienteActualizado);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteDto> actualizarParcialmenteCliente(
            @PathVariable Long id,
            @RequestBody ClienteDto clienteDto) {
        // Para actualizaciones parciales, no validamos todos los campos
        ClienteDto clienteActualizado = clienteService.actualizarCliente(id, clienteDto);
        return ResponseEntity.ok(clienteActualizado);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ClienteDto> cambiarEstadoCliente(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        Boolean estado = body.get("estado");
        ClienteDto clienteActualizado = clienteService.cambiarEstadoCliente(id, estado);
        return ResponseEntity.ok(clienteActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminarCliente(@PathVariable Long id) {
        clienteService.eliminarCliente(id);

        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Cliente eliminado exitosamente (desactivado)");
        respuesta.put("clienteId", id.toString());

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}/fisico")
    public ResponseEntity<Map<String, String>> eliminarClienteFisicamente(@PathVariable Long id) {
        clienteService.eliminarClienteFisicamente(id);

        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Cliente eliminado físicamente de la base de datos");
        respuesta.put("clienteId", id.toString());

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/clienteId/{clienteId}")
    public ResponseEntity<ClienteDto> obtenerClientePorClienteId(@PathVariable String clienteId) {
        return clienteService.buscarPorClienteId(clienteId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ClienteDto>> obtenerTodosLosClientes() {
        List<ClienteDto> clientes = clienteService.listarTodos();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "client-service");
        health.put("timestamp", java.time.LocalDateTime.now());

        return ResponseEntity.ok(health);
    }
}
