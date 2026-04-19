package network.utils;

import network.server.ClientRpcWorker;
import service.IConcursServices;
import java.net.Socket;

public class ConcursRpcConcurrentServer extends AbstractConcurrentServer {
    private IConcursServices concursServer;

    public ConcursRpcConcurrentServer(int port, IConcursServices concursServer) {
        super(port);
        this.concursServer = concursServer;
    }

    @Override
    protected Thread createWorker(Socket client) {
        ClientRpcWorker worker = new ClientRpcWorker(concursServer, client);
        return new Thread(worker);
    }
}