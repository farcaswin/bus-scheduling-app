package mpp2025.Repository;

import mpp2025.Domain.OfficePerson;

import java.util.List;

public interface OfficePersonRepository extends Repository<Integer, OfficePerson>{
    List<OfficePerson> findByUsername(String username);
    boolean existsOfficePerson(String username, String password);
}
