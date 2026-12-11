package main;

import dataStream.DataStream;
import java.io.FileOutputStream;
import java.io.IOException;

import crc.Buffer;
import dataStream.DataFrame;
import exceptions.CRCExecption;
import exceptions.DeserializationException;
import listeners.Server;
/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 *
 * Class Receiver
 *
 * Entite representant le recepteur
 *
 * Recoit les donnees et se comportement comme vu dans le cours (rejet, acquitement, poll)
 *
 * Affiche le message recu tel quel avec les erreurs et les retransmissions
 *
 * Lancez d'abord "Receiver.main" avec le numero de port AVANT de lancer "Sender.main"
 */

public class Receiver {

    private Buffer data = new Buffer();
    private int nextFrameExepected = 0;
    private int windowSize = -1;
    private Server listener;

    public Receiver(int port) throws IOException {
        listener = new Server(port);
    }

    public Buffer getData() {
        return data;
    }


    /**
     * Roule la simulation cote recepteur et ecoute sur le port passe en parametre
     *
     * @throws IOException erreur de deserialisation des donnees, IO et decodage du bit Stuffing
     */
    public void run() throws IOException {
        DataStream stream = listener.accept();
        stream.printLog(true);

        boolean finished = false;
        DataFrame lastRecievedFrame = null; // garde la derniere trame en tampon, pour eviter les bug (a voir si on corerige ?)

        while (!finished) {
            DataFrame callBack = null; // La trame de reponse du recepteur
            try {
                DataFrame frame = stream.readFrame();

                if (frame.type == DataFrame.TYPE_CONNECTION) {
                    // On attend s'attends a recevoir la premiere trame
                    windowSize = frame.num;
                    callBack = DataFrame.acknowledge(0);
                } else if (frame.type == DataFrame.TYPE_INFO) {
                    // Si la trame recue n'est pas arrivee dans le bon ordre, on rejete de suite
                    if (frame.num != nextFrameExepected) {
                        callBack = DataFrame.reject(nextFrameExepected);
                    } else {
                        // Sinon on ajoute en memoire tampon la frame, et on attends la suivante
                        data.push(frame.data);
                        nextFrameExepected = (nextFrameExepected + 1) % windowSize; //On deplace la fentre d'un cran vers la droite tout en maintenant sa taille donc
                        callBack = DataFrame.acknowledge(nextFrameExepected);
                    }
                    // Si on recoit un poll
                } else if (frame.type == DataFrame.TYPE_POLL) {
                    lastRecievedFrame = null; // forget was the last frame was
                    callBack = DataFrame.acknowledge(nextFrameExepected);
                } else if (frame.type == DataFrame.TYPE_END) {
                    // we got the final frame, stop receiving
                    finished = true;
                }
            } catch (DeserializationException | CRCExecption e) {
                // deserialization/CRCExecption check error, reject the frame
                lastRecievedFrame = null;
                callBack = DataFrame.reject(nextFrameExepected);
            }

            // avoid sending duplicate frames
            if (callBack != null && !callBack.equals(lastRecievedFrame)) {
                stream.writeFrame(callBack);
                lastRecievedFrame = callBack;
            }

        }
    }

    public static void main(String[] args) throws IOException {
        if(args.length == 0 || args.length > 2 ) {
            System.out.println("Usage: Receiver <port> [output-file]   (default output: messageRecu.txt)");
            System.out.print("Got instead : ");
            if(args.length == 0){
                System.out.print("[None]");
            } else {
                for (int i = 0; i < args.length; i++) {
                    System.out.print(args[i]+"\t");
                }
            }

        } else {

            Receiver Receiver = new Receiver(Integer.parseInt(args[0]));
            Receiver.run();

            String outFile = args.length > 1 ? args[1] : "messageRecu.txt";
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(Receiver.data.toBytes());
            }
            System.out.println("\nMessage written to " + outFile);
        }

    }

}