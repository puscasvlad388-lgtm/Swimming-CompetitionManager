package repository;

import model.Angajat;

public interface AngajatRepository extends Repository<Long, Angajat> {

    Angajat findByUsernameAndPassword(String username, String password);
}