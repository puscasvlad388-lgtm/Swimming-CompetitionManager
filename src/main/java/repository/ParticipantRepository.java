package repository;

import model.Participant;

public interface ParticipantRepository extends Repository<Long, Participant> {

    Iterable<Participant> findByProba(Long idProba);
}