package com.seatforge.backend.identity.repository;

import com.seatforge.backend.identity.entity.UserRole;
import com.seatforge.backend.identity.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    boolean existsByIdUserIdAndIdRoleId(Long userId, Long roleId);
}

