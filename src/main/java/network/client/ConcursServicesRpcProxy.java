package network.client;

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
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConcursServicesRpcProxy implements IConcursServices {
    private String host;
    private int port;

    private IConcursObserver client;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    public ConcursServicesRpcProxy(String host, int port) {
        this.host = host;
        this.port = port;
        this.qresponses = new LinkedBlockingQueue<>();
    }

    private void initializeConnection() throws Exception {
        try {
            connection = new Socket(host, port);
            output = new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input = new ObjectInputStream(connection.getInputStream());
            finished = false;
            startReader();
        } catch (IOException e) {
            e.printStackTrace();
            throw new Exception("Eroare la conectarea cu serverul: " + e.getMessage());
        }
    }

    private void closeConnection() {
        finished = true;
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null) connection.close();
            client = null;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendRequest(Request request) throws Exception {
        try {
            output.writeObject(request);
            output.flush();
        } catch (IOException e) {
            throw new Exception("Eroare la trimiterea cererii: " + e.getMessage());
        }
    }

    private Response readResponse() throws Exception {
        Response response = null;
        try {
            response = qresponses.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return response;
    }

    @Override
    public Angajat login(String username, String password, IConcursObserver client) throws Exception {
        initializeConnection();
        Angajat a = new Angajat(null, username, password);
        Request req = new Request.Builder().type(RequestType.LOGIN).data(a).build();
        sendRequest(req);
        Response response = readResponse();

        if (response.getType() == ResponseType.OK) {
            this.client = client;
            return (Angajat) response.getData();
        }
        if (response.getType() == ResponseType.ERROR) {
            closeConnection();
            throw new Exception(response.getData().toString());
        }
        return null;
    }

    @Override
    public void logout(Angajat angajat, IConcursObserver client) throws Exception {
        Request req = new Request.Builder().type(RequestType.LOGOUT).data(angajat).build();
        sendRequest(req);
        Response response = readResponse();
        closeConnection();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
    }

    @Override
    public List<ProbaDTO> getToateProbeleDTO() throws Exception {
        Request req = new Request.Builder().type(RequestType.GET_PROBE).build();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
        return (List<ProbaDTO>) response.getData();
    }

    @Override
    public List<ParticipantDTO> getParticipantiDTO(Long idProba) throws Exception {
        Request req = new Request.Builder().type(RequestType.GET_PARTICIPANTI).data(idProba).build();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
        return (List<ParticipantDTO>) response.getData();
    }

    @Override
    public void inscrieParticipant(String nume, Integer varsta, List<Proba> probeSelectate) throws Exception {
        Object[] data = new Object[]{nume, varsta, probeSelectate};
        Request req = new Request.Builder().type(RequestType.INSCRIERE).data(data).build();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
    }

    @Override
    public void modificaParticipant(Long idParticipant, String nume, Integer varsta, List<Proba> probeNoi) throws Exception {
        Object[] data = new Object[]{idParticipant, nume, varsta, probeNoi};
        Request req = new Request.Builder().type(RequestType.MODIFICA_PARTICIPANT).data(data).build();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
    }

    @Override
    public List<Long> getIdsProbePentruParticipant(Long idParticipant) throws Exception {
        Request req = new Request.Builder().type(RequestType.GET_IDS_PROBE).data(idParticipant).build();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new Exception(response.getData().toString());
        }
        return (List<Long>) response.getData();
    }

    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.start();
    }

    private class ReaderThread implements Runnable {
        public void run() {
            while (!finished) {
                try {
                    Object response = input.readObject();
                    System.out.println("Raspuns primit de la server...");
                    if (((Response) response).getType() == ResponseType.UPDATE) {
                        try {
                            client.probaUpdated();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        try {
                            qresponses.put((Response) response);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                } catch (Exception e) {
                    System.out.println("S-a intrerupt citirea de la server " + e);
                    break;
                }
            }
        }
    }
}