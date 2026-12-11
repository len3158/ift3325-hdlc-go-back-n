package main;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedList;

import dataStream.DataStream;
import exceptions.ErrorGenerator;
import crc.Buffer;
import exceptions.CRCExecption;
import exceptions.DeserializationException;
import dataStream.DataFrame;
/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 *
 * Class Sender
 *
 * Entite representant la source
 *
 * Implemente l'algorithme Go-Back-N
 *
 */

public class Sender {

    // L'emetteur comprends un buffer qui garde en memoire les dernieres trames envoyees
    private LinkedList<Buffer> buffer = new LinkedList<>();
    private LinkedList<WindowElement> window = new LinkedList<>(); //La fenetre du "Sliding-Window", liste conteneant plusieurs
    // objets de type WindowElement
    private int seqNum = 0;
    private DataStream stream; // Element de la fentre contenant les "donnees" vue de haut niveau (Fagnon+type+num+data+crc+fagnon)
    private int windowSize; //Taille de la fentre (etablie a 7 par defaut)
    private String machineName;

    // Constructeur
    public Sender(DataStream stream, int windowSize) throws IOException {
        this.stream = stream;
        this.windowSize = windowSize;
    }

    // Chaque element de la fenetre est son propre element instancie par sa propre classe
    /*
         __________________ __________________
        |                  |                  |
        |   Window Element |   Window Element |
        |__________________|__________________|
      <---------------- Window ----------------->
     */
    public static class WindowElement {
        public byte num;
        public Buffer data;

        public WindowElement(byte num, Buffer data) {
            this.num = num;
            this.data = data;
        }
    }

    private int nextSeqNum() {
        int temp = seqNum;
        seqNum = (seqNum + 1) % windowSize;
        return temp;
    }

    public String getMachineName() {
        return machineName;
    }

    private void setMachineName(String host){
        this.machineName = host;
    }



    /**
     * Methode Go-Back-N
     * Deux utilisations pour cette methode, une pour renvoyer la fenetre sur les prochaines trames a envoyer lorsque nous
     * avons envoye 7 trames, l'autre pour revenir en arriere en cas de demande de renvoi
     *
     * @throws IOException erreur lors de l'acces aux donnees de la fenetre de la trame
     */
    // Procedure Go-Back-N
    // En cas d'erreur, on peut avoir la taille de la fenetre qui decroit meme si tous les elements
    // n'ont pas ete acquites, pour palier a ce probleme
    // On verifie en tous temps la taille de la fenetre et remet le dernier element qui n'a pas ete acquitte
    private void goBackN() throws IOException {
        // On reprends le dernier element element non acquitte dans la fenetre
        // Et renvoies tous les suivants, on mets a jours le buffer egalement
        if (window.size() < windowSize) {
            while (!buffer.isEmpty() && window.size() < windowSize) {
                window.add(new WindowElement((byte) nextSeqNum(), buffer.removeFirst()));
            }
        }
        // On renvoie tous les elements qui n'ont pas ete acquite contenus dans la fenetre
        for (WindowElement item : window) {
            stream.writeFrame(DataFrame.newInfo(item.num, item.data));
        }
    }

    /**
     * Methode clearAcknowledgedFrame
     *
     * @param num numero de la fenetre qui viens d'etre acquite que l'on enleve du "buffer" (pas la fenetre)
     */
    // Apres acuitement de une ou plusieurs trames, on doit les enlever de la fenetre (avant de la faire glisser)
    private void clearAcknowledgedFrame(byte num) {
        while (!window.isEmpty()) {
            if (window.getFirst().num != num) {
                window.removeFirst();
            } else {
                break;
            }
        }
    }

    /**
     * Methode send
     *
     * Permet d'envoyer une (ou plusieurs) trames contenue dans le buffer
     *
     * @param bufferToSend Trame(s) a envoyer
     */
    // Envoyer une trame contenue dans le buffer
    public void send(Buffer bufferToSend) {
        //On a charge tout le fichier dans un buffer, maintenant on va chercher le caractere de fin de ligne '\n'
        //Et prendre tout les caracteres avant le '\n' pour les mettres dans une trame
        //Ces donnees la vont donc nous donner notre MTU pour chaque trame
        int token = 0;
        for (int start = 0; start < bufferToSend.length(); start ++) {
            //La source va "precharger" tout le contenu du fichier source a envoyer
            //Chaque MTU aura une valeur differente puisque on considere que la fin d'une ligne represente une trame a envoyer
            if (bufferToSend.get(start) == '\n'){
                //Extrait la longueur de la chaine en envoyer comme etant le MTU
                DataFrame.MTU = start-token;
                System.out.println("MTU: "+ DataFrame.MTU); //On a plus besoin de la propriété "DataFrame.MTU" mais elle est la a titre
                // Informatif
                buffer.add(bufferToSend.cut(token,start));
                token = start;
            }
        }
        // Envoyer aussi ce qui reste apres le dernier '\n' (dont le '\n' final lui-meme)
        if (token < bufferToSend.length()) {
            buffer.add(bufferToSend.cut(token, bufferToSend.length()));
        }
    }

    /**
     * Methode run
     *
     * Roule la simulation du projet
     *
     * @throws IOException erreur lors de la lecture du contenu de la fentre de trame, des donnees des trames
     */
    // Roule la simulation entre la source et la destination
    public void run() throws IOException {
        // Etablit la connection avec la taille de la fenetre en parametre
        stream.writeFrame(DataFrame.connect(windowSize));

        // Puisque on doit envoyer un poll a la fin de la transmission
        boolean poll = false;
        while (!buffer.isEmpty() || !window.isEmpty()) {
            goBackN();
            while (!window.isEmpty()) {
                try {
                    DataFrame frame = stream.readFrame();

                    if (frame.type == DataFrame.TYPE_ACKNOWLEDGE) {
                        // Si le receveur acquitte, on enleve les trames qui etaient en attente d'acquitement
                        // de la fenetre, et on deplace celle-ci vers les trames suivantes a envoyer
                        clearAcknowledgedFrame(frame.num);
                        if (poll) {
                            //
                            poll = false;
                            goBackN();
                        }
                    } else if (frame.type == DataFrame.TYPE_REJECT) {
                        // Go-Back-N
                        // Renvoie toutes les fenetres depuis la derniere qui n'a pas ete acquite
                        clearAcknowledgedFrame(frame.num);
                        goBackN();
                    }
                } catch (SocketTimeoutException e) {
                    // En cas de timeout, envoie un poll au receveur
                    stream.writeFrame(DataFrame.poll());
                    poll = true;
                } catch (DeserializationException | CRCExecption e) {
                    System.out.println("deserialization error " + e);
                }
            }
        }
        stream.writeFrame(DataFrame.endStream());
    }

    public static void main(String[] args) throws IOException {
        if(args.length != 4){
            System.out.println("Usage: Sender <host> <port> <file> 0   (0 = Go-Back-N, the only mode implemented)");
            System.out.println("Got instead : ");
            for (int i =0; i<args.length;i++){
                System.out.println(args[i]);
            }
        } else {
            DataStream server = new ErrorGenerator(args[0], Integer.parseInt(args[1]));
            server.printLog(true);
            server.setTimeout(3000); //
            Sender sender = new Sender(server, 7); // Taille de la fenetre = 7, puisque pas de directive dans l'enonce, on va prendre une taille comme dans le cours/exercices/exemples
            sender.setMachineName(args[0]);
            sender.send(new Buffer(Files.readAllBytes(Paths.get(args[2]))));
            sender.run();
        }
    }

}