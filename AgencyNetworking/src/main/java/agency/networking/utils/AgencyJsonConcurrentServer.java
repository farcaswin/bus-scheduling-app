package agency.networking.utils;

import agency.networking.jsonprotocol.AgencyClientJsonWorker;
import agency.services.IAgencyServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

public class AgencyJsonConcurrentServer extends AbsConcurrentServer{
    private IAgencyServices chatServer;
    private static Logger logger = LogManager.getLogger(AgencyJsonConcurrentServer.class);

    public AgencyJsonConcurrentServer(int port, IAgencyServices chatServer) {
        super(port);
        this.chatServer = chatServer;
        logger.info("AgencyJsonConcurrentServer created");
    }

    @Override
    protected Thread createWorker(Socket client) {
        AgencyClientJsonWorker worker = new AgencyClientJsonWorker(chatServer, client);

        Thread thread = new Thread(worker);
        return thread;
    }
}
