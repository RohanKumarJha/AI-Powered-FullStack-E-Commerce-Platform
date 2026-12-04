
package com.ecommerce.service.impl;

import com.ecommerce.dto.request.RoleRequest;
import com.ecommerce.dto.response.RoleResponse;
import com.ecommerce.exception.BusinessRuleViolationException;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.mapper.RoleMapper;
import com.ecommerce.model.Role;
import com.ecommerce.model.enums.RoleType;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.service.RoleService;
import com.ecommerce.service.factory.RoleFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleFactory roleFactory;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        if (roleRepository.existsByRoleType(request.getRoleType())) {
            throw new ResourceAlreadyExistsException(
                    "Role",
                    "roleType",
                    request.getRoleType()
            );
        }
        Role role = roleFactory.createRole(request);
        Role savedRole = roleRepository.save(role);
        log.info("Role created successfully with roleId: {}",
                savedRole.getRoleId());
        return roleMapper.toResponse(savedRole);
    }

    @Override
    @Transactional
    public RoleResponse updateRole(Long roleId, RoleRequest request) {
        Role role = roleFactory.getRoleById(roleId);
        boolean roleTypeChanged =
                role.getRoleType() != request.getRoleType();
        if (roleTypeChanged) {
            if (isSystemRole(role.getRoleType())) {
                throw new BusinessRuleViolationException(
                        "The role type of a predefined system role cannot be changed."
                );
            }
            if (roleRepository.countUsersByRoleId(roleId) > 0) {
                throw new BusinessRuleViolationException(
                        "Cannot change the role type because users are assigned to this role."
                );
            }
            if (roleRepository.existsByRoleType(request.getRoleType())) {
                throw new ResourceAlreadyExistsException(
                        "Role",
                        "roleType",
                        request.getRoleType()
                );
            }
            role.setRoleType(request.getRoleType());
        }
        role.setDescription(request.getDescription());
        Role updatedRole = roleRepository.save(role);
        log.info("Role updated successfully with roleId: {}", roleId);
        return roleMapper.toResponse(updatedRole);
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {
        Role role = roleFactory.getRoleById(roleId);
        if (isSystemRole(role.getRoleType())) {
            throw new BusinessRuleViolationException(
                    "Predefined system roles cannot be deleted."
            );
        }
        if (roleRepository.countUsersByRoleId(roleId) > 0) {
            throw new BusinessRuleViolationException(
                    "Cannot delete this role because it is currently assigned to users."
            );
        }
        roleRepository.delete(role);
        log.info("Role deleted successfully with roleId: {}", roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        List<RoleResponse> roleResponses = roleRepository.findAll()
                .stream()
                .map(roleMapper::toResponse)
                .toList();
        log.info("Retrieved all roles successfully");
        return roleResponses;
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getRoleById(Long roleId) {
        Role role = roleFactory.getRoleById(roleId);
        log.info("Retrieved role successfully with roleId: {}", roleId);
        return roleMapper.toResponse(role);
    }

    private boolean isSystemRole(RoleType roleType) {
        return roleType == RoleType.ADMIN
                || roleType == RoleType.CUSTOMER
                || roleType == RoleType.SELLER;
    }
}
