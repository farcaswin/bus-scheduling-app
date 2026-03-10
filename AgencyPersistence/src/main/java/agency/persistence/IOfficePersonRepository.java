package agency.persistence;

import agency.model.OfficePerson;

import java.util.List;

public interface IOfficePersonRepository extends IRepository<Integer, OfficePerson>{
    List<OfficePerson> findByUsername(String username);
    boolean existsOfficePerson(String username, String password);
}