package com.devsu.banking.account.repository;


import com.devsu.banking.account.entity.Cuenta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    /**
     * Verificar si existe una cuenta con el número dado
     */
    boolean existsByNumeroCuenta(String numeroCuenta);

    /**
     * Buscar cuenta por número de cuenta con movimientos (fetch join)
     */
    @EntityGraph(attributePaths = {"movimientos"})
    @Query("SELECT c FROM Cuenta c WHERE c.numeroCuenta = :numeroCuenta")
    Optional<Cuenta> findByNumeroCuentaWithMovimientos(@Param("numeroCuenta") String numeroCuenta);

    /**
     * Buscar cuenta por número de cuenta
     */
    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);

    /**
     * Buscar cuentas por clienteId con movimientos (optimizado)
     */
    @EntityGraph(attributePaths = {"movimientos"})
    @Query("SELECT c FROM Cuenta c WHERE c.clienteId = :clienteId")
    List<Cuenta> findByClienteIdWithMovimientos(@Param("clienteId") String clienteId);

    /**
     * Buscar cuentas por clienteId
     */
    List<Cuenta> findByClienteId(String clienteId);


}
