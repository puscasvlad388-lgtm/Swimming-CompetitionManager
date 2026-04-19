import network.utils.ConcursRpcConcurrentServer;
import network.utils.AbstractServer;
import network.utils.ServerException;
import repository.Db.AngajatDbRepository;
import repository.Db.InscriereDbRepository;
import repository.Db.ParticipantDbRepository;
import repository.Db.ProbaDbRepository;
import service.ConcursService;
import service.IConcursServices;
import validator.ParticipantValidator;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        Properties serverProps = new Properties();
        try {
            serverProps.load(new FileReader("src/main/resources/bd.properties"));
            System.out.println("Proprietati baza de date incarcate...");
        } catch (IOException e) {
            System.err.println("Eroare la gasirea fisierului bd.properties " + e);
            return;
        }


        AngajatDbRepository angajatRepo = new AngajatDbRepository(serverProps);
        ProbaDbRepository probaRepo = new ProbaDbRepository(serverProps);
        ParticipantDbRepository participantRepo = new ParticipantDbRepository(serverProps);
        InscriereDbRepository inscriereRepo = new InscriereDbRepository(serverProps);
        ParticipantValidator validator = new ParticipantValidator();


        IConcursServices concursService = new ConcursService(angajatRepo, probaRepo, participantRepo, inscriereRepo, validator);

        System.out.println("Pornire server pe portul 55555...");
        AbstractServer server = new ConcursRpcConcurrentServer(55555, concursService);
        try {
            server.start();
        } catch (ServerException e) {
            System.err.println("Eroare pornire server: " + e.getMessage());
        }
    }
}