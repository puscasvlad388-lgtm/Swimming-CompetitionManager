package network.utils;

import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;


public abstract class AbstractServer {
    private int port;
    private ServerSocket server;

    public AbstractServer(int port) {
        this.port = port;
    }

    public void start() throws ServerException {
        try {
            server = new ServerSocket(port, 50, java.net.InetAddress.getByName("127.0.0.1"));
            while (true) {
                System.out.println("Astept clienti pe portul " + port + "...");
                Socket client = server.accept();
                System.out.println("Client conectat!");
                processRequest(client);
            }
        } catch (IOException e) {
            throw new ServerException("Eroare la pornirea serverului", e);
        } finally {
            try {
                if (server != null) server.close();
            } catch (IOException e) {
                System.err.println("Eroare la oprirea serverului " + e);
            }
        }
    }

    protected abstract void processRequest(Socket client);
}