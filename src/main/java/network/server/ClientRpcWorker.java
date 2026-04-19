package network.server;

import dto.ParticipantDTO;
import dto.ProbaDTO;
import model.Angajat;
import model.Proba;
import network.rpcprotocol.Request;
import network.rpcprotocol.RequestType;
import network.rpcprotocol.Response;
import network.rpcprotocol.ResponseType;
import service.IConcursObserver;
import service.IConcursServices;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientRpcWorker implements Runnable, IConcursObserver {
    private IConcursServices server;
    private Socket connection;

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected;

    public ClientRpcWorker(IConcursServices server, Socket connection) {
        this.server = server;
        this.connection = connection;
        try {
            output = new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input = new ObjectInputStream(connection.getInputStream());
            connected = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while (connected) {
            try {
                Object request = input.readObject();
                Response response = handleRequest((Request) request);
                if (response != null) {
                    sendResponse(response);
                }
            } catch (Exception e) {
                if (connected) {
                    System.out.println("Eroare la procesarea cererii: " + e);
                }
                break;
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            System.out.println("Eroare la inchiderea conexiunii: " + e);
        }
    }

    private Response handleRequest(Request request) {
        Response response = null;
        try {
            switch (request.getType()) {
                case LOGIN:
                    System.out.println("Cerere de Login primita...");
                    Angajat a = (Angajat) request.getData();
                    Angajat angajatLogat = server.login(a.getUsername(), a.getPassword(), this);
                    response = new Response.Builder().type(ResponseType.OK).data(angajatLogat).build();
                    break;
                case LOGOUT:
                    System.out.println("Cerere de Logout primita...");
                    Angajat aLog = (Angajat) request.getData();
                    server.logout(aLog, this);
                    connected = false;
                    response = new Response.Builder().type(ResponseType.OK).build();
                    break;
                case GET_PROBE:
                    System.out.println("Cerere de Get Probe primita...");
                    List<ProbaDTO> probe = server.getToateProbeleDTO();
                    response = new Response.Builder().type(ResponseType.OK).data(probe).build();
                    break;
                case GET_PARTICIPANTI:
                    System.out.println("Cerere de Get Participanti primita...");
                    Long idProba = (Long) request.getData();
                    List<ParticipantDTO> participanti = server.getParticipantiDTO(idProba);
                    response = new Response.Builder().type(ResponseType.OK).data(participanti).build();
                    break;
                case INSCRIERE:
                    System.out.println("Cerere de Inscriere primita...");
                    Object[] params = (Object[]) request.getData();
                    String nume = (String) params[0];
                    Integer varsta = (Integer) params[1];
                    List<Proba> probeSelectate = (List<Proba>) params[2];
                    server.inscrieParticipant(nume, varsta, probeSelectate);
                    response = new Response.Builder().type(ResponseType.OK).build();
                    break;
                case MODIFICA_PARTICIPANT:
                    System.out.println("Cerere de Modificare Participant primita...");
                    Object[] modParams = (Object[]) request.getData();
                    Long idPart = (Long) modParams[0];
                    String numeMod = (String) modParams[1];
                    Integer varstaMod = (Integer) modParams[2];
                    List<Proba> probeNoi = (List<Proba>) modParams[3];
                    server.modificaParticipant(idPart, numeMod, varstaMod, probeNoi);
                    response = new Response.Builder().type(ResponseType.OK).build();
                    break;
                case GET_IDS_PROBE:
                    System.out.println("Cerere de Get Ids Probe primita...");
                    Long idParticipant = (Long) request.getData();
                    List<Long> ids = server.getIdsProbePentruParticipant(idParticipant);
                    response = new Response.Builder().type(ResponseType.OK).data(ids).build();
                    break;
            }
        } catch (Exception e) {
            response = new Response.Builder().type(ResponseType.ERROR).data(e.getMessage()).build();
        }
        return response;
    }

    private void sendResponse(Response response) throws IOException {
        System.out.println("Trimit raspuns: " + response.getType());
        output.writeObject(response);
        output.flush();
    }

    @Override
    public void probaUpdated() throws Exception {
        Response resp = new Response.Builder().type(ResponseType.UPDATE).build();
        System.out.println("Trimit notificare UPDATE catre client...");
        try {
            sendResponse(resp);
        } catch (IOException e) {
            throw new Exception("Eroare trimitere update: " + e);
        }
    }
}