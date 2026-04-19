package service;

import dto.ParticipantDTO;
import dto.ProbaDTO;
import model.*;
import repository.*;
import validator.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ConcursService implements IConcursServices {
    private AngajatRepository angajatRepo;
    private ProbaRepository probaRepo;
    private ParticipantRepository participantRepo;
    private InscriereRepository inscriereRepo;
    private Validator<Participant> participantValidator;


    private Map<String, IConcursObserver> loggedClients;

    public ConcursService(AngajatRepository angajatRepo, ProbaRepository probaRepo,
                          ParticipantRepository participantRepo, InscriereRepository inscriereRepo,
                          Validator<Participant> participantValidator) {
        this.angajatRepo = angajatRepo;
        this.probaRepo = probaRepo;
        this.participantRepo = participantRepo;
        this.inscriereRepo = inscriereRepo;
        this.participantValidator = participantValidator;
        this.loggedClients = new ConcurrentHashMap<>();
    }

    @Override
    public synchronized Angajat login(String username, String password, IConcursObserver client) throws Exception {

        String hashedPassword = utils.PasswordUtils.hashPassword(password);


        Angajat angajat = angajatRepo.findByUsernameAndPassword(username, hashedPassword);

        if (angajat != null) {
            if (loggedClients.get(angajat.getUsername()) != null) {
                throw new Exception("Angajatul este deja logat!");
            }
            loggedClients.put(angajat.getUsername(), client);
            return angajat;
        } else {
            throw new Exception("Autentificare esuata. Username sau parola incorecte.");
        }


    }

    @Override
    public synchronized void logout(Angajat angajat, IConcursObserver client) throws Exception {
        IConcursObserver localClient = loggedClients.remove(angajat.getUsername());
        if (localClient == null) {
            throw new Exception("Angajatul " + angajat.getUsername() + " nu este logat.");
        }
    }

    @Override
    public synchronized List<ProbaDTO> getToateProbeleDTO() throws Exception {
        List<ProbaDTO> rezultat = new ArrayList<>();
        probaRepo.findAll().forEach(p -> {
            int nr = (int) StreamSupport.stream(participantRepo.findByProba(p.getId()).spliterator(), false).count();
            rezultat.add(new ProbaDTO(p.getId(), p.getDistanta(), p.getStil(), nr));
        });
        return rezultat;
    }

    @Override
    public synchronized List<ParticipantDTO> getParticipantiDTO(Long idProba) throws Exception {
        return StreamSupport.stream(participantRepo.findByProba(idProba).spliterator(), false)
                .map(p -> {
                    int nrProbe = (int) StreamSupport.stream(inscriereRepo.findByParticipant(p.getId()).spliterator(), false).count();
                    return new ParticipantDTO(p.getId(), p.getNume(), p.getVarsta(), nrProbe);
                })
                .collect(Collectors.toList());
    }

    @Override
    public synchronized void inscrieParticipant(String nume, Integer varsta, List<Proba> probeSelectate) throws Exception {
        Participant participant = new Participant(null, nume, varsta);
        participantValidator.validate(participant);

        Participant salvat = participantRepo.save(participant);

        for (Proba p : probeSelectate) {
            inscriereRepo.save(new Inscriere(null, salvat.getId(), p.getId()));
        }


        notifyLoggedInClients();
    }

    @Override
    public synchronized void modificaParticipant(Long idParticipant, String nume, Integer varsta, List<Proba> probeNoi) throws Exception {
        Participant p = new Participant(idParticipant, nume, varsta);
        participantValidator.validate(p);
        participantRepo.update(p);

        Iterable<Inscriere> inscrieriVechi = inscriereRepo.findByParticipant(idParticipant);
        for (Inscriere i : inscrieriVechi) {
            inscriereRepo.delete(i.getId());
        }

        for (Proba proba : probeNoi) {
            inscriereRepo.save(new Inscriere(null, idParticipant, proba.getId()));
        }


        notifyLoggedInClients();
    }

    @Override
    public synchronized List<Long> getIdsProbePentruParticipant(Long idParticipant) throws Exception {
        return StreamSupport.stream(inscriereRepo.findByParticipant(idParticipant).spliterator(), false)
                .map(Inscriere::getIdProba)
                .collect(Collectors.toList());
    }

    private void notifyLoggedInClients() {

        ExecutorService executor = Executors.newFixedThreadPool(5);
        for (IConcursObserver client : loggedClients.values()) {
            executor.execute(() -> {
                try {
                    System.out.println("Notificam un client de update-ul probelor...");
                    client.probaUpdated();
                } catch (Exception e) {
                    System.err.println("Eroare la notificarea clientului: " + e);
                }
            });
        }
        executor.shutdown();
    }
}