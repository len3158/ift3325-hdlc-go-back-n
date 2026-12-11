package dataStream;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

import exceptions.DeserializationException;
import exceptions.CRCExecption;
import crc.Buffer;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * Class DataStream
 *
 * Cette classe gere le logging des evenements entre la source et la destination, les appels aux traitements
 * lors de la lecture et de l'ecriture d'un trame
 *
 * Entite tertiaire qui connecte la source et la destination sur les sockets
 *
 */
public class DataStream {

    private ArrayList<String> log = new ArrayList<>();
    private boolean printLog = false;
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    // Instanciation du socket
    public DataStream(String host, int port) throws IOException {
        this(new Socket(host, port));
    }

    // Liaison entre le flux de donnees entrant et sortant du serveur (socket)
    public DataStream(Socket socket) throws IOException {
        this.socket = socket;
        in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    // Constructeur par defaut
    public DataStream() throws IOException {
    }

    //On cree un timeout artificiel a notre connexion pour que l'on simule une connection reelle
    //sinon tout irait trop vite
    public void setTimeout(int timeout) throws IOException {
        socket.setSoTimeout(timeout);
    }

    public DataFrame readFrame() throws IOException, DeserializationException, CRCExecption {
        return readFrame(true);
    }

    protected DataFrame readFrame(boolean verboose) throws IOException, DeserializationException, CRCExecption {
        Buffer buf = new Buffer();
        byte data;

        // Lit le flux de donnees sans aucun traitement tant que l'on a pas decode le fagnon du type de la trame
        do {
            data = in.readByte();
        } while (data != DataFrame.FRAME_FLAG);
        buf.push(data);

        // Accumule les donnees dans un buffer jusqu'a ce que l'on rencontre le fagnon de fin de trame
        do {
            data = in.readByte();
            buf.push(data);
        } while (data != DataFrame.FRAME_FLAG);

        DataFrame f = DataFrame.deserialize(buf);
        appendLog("Recu ---> ", f, verboose);
        return f;
    }

    public void writeFrame(DataFrame f) throws IOException {
        appendLog("Envoi ---> ", f);
        Buffer buf = f.serialize();
        buf.writeTo(out);
        out.flush(); //renitialise l'emplacement memoire de dataOut car on va surement l'utiliser a la prochaine
        // insertion dans le log
    }

    protected void appendLog(String event) {
        appendLog(event, "",true);
    }

    protected void appendLog(String event, DataFrame f) {
        appendLog(event, f, true);
    }

    protected void appendLog(String event, DataFrame f, boolean verbose) {
        appendLog(event, f.toString(), verbose);
    }

    protected void appendLog(String event, String msg, boolean verbose) {
        String entry = String.format("%26s %s", event, msg);
        log.add(entry);
        if (this.printLog && verbose) {
            System.out.println(entry);
        }
    }

    public void printLog(boolean printLog) {
        this.printLog = printLog;
    }

    public void printLog() {
        for (String msg : log) {
            System.out.println(msg);
        }
    }
}