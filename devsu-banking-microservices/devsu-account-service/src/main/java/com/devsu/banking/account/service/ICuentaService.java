package com.devsu.banking.account.service;

import com.devsu.banking.account.dto.CuentaDto;

import java.util.List;

/**
 * Servicio para gestión de cuentas bancarias.
 * Define operaciones CRUD siguiendo SOLID principles.
 */
public interface ICuentaService {

    CuentaDto crearCuenta(CuentaDto cuentaDto);

    CuentaDto actualizarCuenta(Long id, CuentaDto cuentaDto);

    CuentaDto actualizarPorNumeroCuenta(String numeroCuenta, CuentaDto cuentaDto);

    CuentaDto cambiarEstadoCuenta(Long id, Boolean estado);

    void eliminarCuenta(Long id);

    void eliminarCuentaFisicamente(Long id);

    CuentaDto obtenerCuentaPorNumero(String numeroCuenta);

    List<CuentaDto> obtenerTodasLasCuentas();

    List<CuentaDto> obtenerCuentasPorCliente(String clienteId);
}
