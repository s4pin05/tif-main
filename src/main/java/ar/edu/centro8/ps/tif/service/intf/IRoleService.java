package ar.edu.centro8.ps.tif.service.intf;

import ar.edu.centro8.ps.tif.model.Role;

import java.util.List;
import java.util.Optional;

public interface IRoleService {

    List<Role> findAll();

    Optional<Role> findById(Long id);

    Role save(Role role);

    void deleteById(Long id);

    Role update(Long id, Role role);
}
