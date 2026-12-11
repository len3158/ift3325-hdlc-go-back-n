package listeners;

import dataStream.DataStream;

import java.net.Socket;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 *
 * Class Server
 *
 * Exception personnalise lors de la deserialization des donnees (ex : quand on retire le bitstuffing)
 *
 */
public class Server {

    // Code insipre des exemples de la documentation de java
    private ServerSocket server;

    public Server(int port) throws IOException {
        server = new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(port));
    }

    public DataStream accept() throws IOException {
        Socket socket = server.accept();
        return new DataStream(socket);
    }

}