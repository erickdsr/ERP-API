package com.distribuidora.system_oficina.role.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.distribuidora.system_oficina.role.entity.Role;
public interface RoleRepository extends JpaRepository<Role, Integer> {

}
