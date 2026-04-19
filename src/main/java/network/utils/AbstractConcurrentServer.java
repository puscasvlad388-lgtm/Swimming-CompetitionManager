package network.utils;

import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



public abstract class AbstractConcurrentServer extends AbstractServer {
    private ExecutorService executor;

    public AbstractConcurrentServer(int port) {
        super(port);

        this.executor = Executors.newFixedThreadPool(5);
    }

    @Override
    protected void processRequest(Socket client) {
        Thread worker = createWorker(client);
        executor.execute(worker);
    }

    protected abstract Thread createWorker(Socket client);
}