package agency.networking.utils;

import agency.networking.utils.AbstractServer;

import java.net.Socket;
import java.util.logging.Logger;

public abstract class AbsConcurrentServer extends AbstractServer {
    private static Logger logger = Logger.getLogger(AbsConcurrentServer.class.getName());

    public  AbsConcurrentServer(int port) {
        super(port);
        logger.info("AbsConcurrentServer started");
    }

    protected void processRequest(Socket client) {
        Thread thread = createWorker(client);
        thread.start();
    }

    protected abstract Thread createWorker(Socket client);
}
