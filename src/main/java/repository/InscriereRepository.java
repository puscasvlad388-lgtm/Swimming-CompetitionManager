package repository;

import model.Inscriere;

public interface InscriereRepository extends Repository<Long, Inscriere> {

    Iterable<Inscriere> findByParticipant(Long idParticipant);
}