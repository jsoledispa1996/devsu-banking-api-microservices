package com.devsu.banking.client.service;



import com.devsu.banking.client.dto.ClienteDto;
import com.devsu.banking.client.entity.Cliente;
import com.devsu.banking.client.exception.ClienteAlreadyExistsException;
import com.devsu.banking.client.exception.ClienteNotFoundException;
import com.devsu.banking.client.repository.ClienteRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de gestión de clientes.
 */
@Service
@Transactional
public class ClienteService implements IClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    @CacheEvict(value = "clientes", allEntries = true)
    public ClienteDto crearCliente(ClienteDto clienteDto) {
        if (clienteRepository.existsByClienteId(clienteDto.getClienteId())) {
            throw ClienteAlreadyExistsException.porClienteId(clienteDto.getClienteId());
        }

        if (clienteRepository.existsByIdentificacion(clienteDto.getIdentificacion())) {
            throw ClienteAlreadyExistsException.porIdentificacion(clienteDto.getIdentificacion());
        }

        Cliente cliente = convertirDtoAEntidad(clienteDto);
        cliente.setEstado(true);

        Cliente clienteGuardado = clienteRepository.save(cliente);
        return convertirEntidadADto(clienteGuardado);
    }

    @Override
    @CacheEvict(value = {"clientes", "clienteByIdentificacion"}, allEntries = true)
    public ClienteDto actualizarCliente(Long id, ClienteDto clienteDto) {
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> ClienteNotFoundException.porId(id));

        if (!clienteExistente.getClienteId().equals(clienteDto.getClienteId()) &&
                clienteRepository.existsByClienteId(clienteDto.getClienteId())) {
            throw ClienteAlreadyExistsException.porClienteId(clienteDto.getClienteId());
        }

        if (!clienteExistente.getIdentificacion().equals(clienteDto.getIdentificacion()) &&
                clienteRepository.existsByIdentificacion(clienteDto.getIdentificacion())) {
            throw ClienteAlreadyExistsException.porIdentificacion(clienteDto.getIdentificacion());
        }

        actualizarCamposCliente(clienteExistente, clienteDto);

        Cliente clienteActualizado = clienteRepository.save(clienteExistente);
        return convertirEntidadADto(clienteActualizado);
    }

    @Override
    @CacheEvict(value = {"clientes", "clienteByIdentificacion"}, allEntries = true)
    public void eliminarCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ClienteNotFoundException.porId(id));

        cliente.setEstado(false);
        clienteRepository.save(cliente);
    }

    @Override
    public void eliminarClienteFisicamente(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw ClienteNotFoundException.porId(id);
        }
        clienteRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClienteDto> buscarPorClienteId(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .map(this::convertirEntidadADto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDto> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::convertirEntidadADto)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = {"clientes", "clienteByIdentificacion"}, allEntries = true)
    public ClienteDto cambiarEstadoCliente(Long id, Boolean estado) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> ClienteNotFoundException.porId(id));

        cliente.setEstado(estado);
        Cliente clienteActualizado = clienteRepository.save(cliente);
        return convertirEntidadADto(clienteActualizado);
    }

    private Cliente convertirDtoAEntidad(ClienteDto dto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setClienteId(dto.getClienteId());
        cliente.setContrasena(dto.getContrasena());
        cliente.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
        return cliente;
    }

    private ClienteDto convertirEntidadADto(Cliente cliente) {
        ClienteDto dto = new ClienteDto();
        dto.setPersonaId(cliente.getPersonaId());
        dto.setNombre(cliente.getNombre());
        dto.setGenero(cliente.getGenero());
        dto.setEdad(cliente.getEdad());
        dto.setIdentificacion(cliente.getIdentificacion());
        dto.setDireccion(cliente.getDireccion());
        dto.setTelefono(cliente.getTelefono());
        dto.setClienteId(cliente.getClienteId());
        dto.setContrasena(cliente.getContrasena());
        dto.setEstado(cliente.getEstado());
        return dto;
    }

    private void actualizarCamposCliente(Cliente cliente, ClienteDto dto) {
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setClienteId(dto.getClienteId());

        if (dto.getContrasena() != null && !dto.getContrasena().trim().isEmpty()) {
            cliente.setContrasena(dto.getContrasena());
        }

        if (dto.getEstado() != null) {
            cliente.setEstado(dto.getEstado());
        }
    }
}
