
package com.ecommerce.repository;

import com.ecommerce.model.Role;
import com.ecommerce.model.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByRoleType(RoleType roleType);

    Optional<Role> findByRoleType(RoleType roleType);

    @Query("""
            SELECT COUNT(u)
            FROM Role r
            JOIN r.users u
            WHERE r.roleId = :roleId
            """)
    long countUsersByRoleId(@Param("roleId") Long roleId);
}
