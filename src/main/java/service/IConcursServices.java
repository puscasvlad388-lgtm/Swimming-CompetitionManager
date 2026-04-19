package service;

import dto.ParticipantDTO;
import dto.ProbaDTO;
import model.Angajat;
import model.Proba;
import java.util.List;

public interface IConcursServices {
    Angajat login(String username, String password, IConcursObserver client) throws Exception;
    void logout(Angajat angajat, IConcursObserver client) throws Exception;
    List<ProbaDTO> getToateProbeleDTO() throws Exception;
    List<ParticipantDTO> getParticipantiDTO(Long idProba) throws Exception;
    void inscrieParticipant(String nume, Integer varsta, List<Proba> probeSelectate) throws Exception;

    void modificaParticipant(Long idParticipant, String nume, Integer varsta, List<Proba> probeNoi) throws Exception;
    List<Long> getIdsProbePentruParticipant(Long idParticipant) throws Exception;
}