package com.devsu.banking.client.service;

import com.devsu.banking.client.dto.ClienteDto;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de clientes bancarios.
 * Define operaciones CRUD siguiendo SOLID principles.
 */
public interface IClienteService {

    ClienteDto crearCliente(ClienteDto clienteDto);

    ClienteDto actualizarCliente(Long id, ClienteDto clienteDto);

    void eliminarCliente(Long id);

    void eliminarClienteFisicamente(Long id);

    Optional<ClienteDto> buscarPorClienteId(String clienteId);

    List<ClienteDto> listarTodos();
}
