package exceptions;

import dataStream.DataFrame;
import dataStream.DataStream;
import crc.Buffer;

import java.io.IOException;
import java.net.Socket;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * Class ErrorGenerator
 *
 * Puisque l'application java est un environnement controle qui marchera dans 99% des cas
 * On doit introdure des erreurs artificielles pour observer comment le comportement en cas d'erreurs
 *
 */

public class ErrorGenerator extends DataStream {

    // Seuil du taux d'erreur
    private static final double ERROR_RATE = 0.05;

    // Construteur, herite des parametre du socket
    public ErrorGenerator(String host, int port) throws IOException {
        super(host, port);
    }

    // Constructeur par defaut
    public ErrorGenerator(Socket socket) throws IOException {
        super(socket);
    }


    /**
     * Comme nous sommes dans un environnement controle, on veut ajouter du "bruit" pour simuler des erreurs
     * On etablit des conditions qui pourraient amener notre systeme a rejeter des trames, en cas de perte ou de corruption
     *
     *
     * @return dataFrame
     * @throws IOException erreur lors du traitement des bits (propre a java)
     * @throws DeserializationException erreur de deserialisation des donnees
     * @throws CRCExecption erreur lors du calcul et de la verification CRC
     */
    @Override
    public DataFrame readFrame() throws IOException, DeserializationException, CRCExecption {
        DataFrame dataFrame = super.readFrame(true);
        //Supposons que le taux d'erreur est inferieur a 5%
        if (dataFrame.type != DataFrame.TYPE_CONNECTION && dataFrame.type != DataFrame.TYPE_END && Math.random() < ERROR_RATE) {
            //On va essayer aleatoirement de simuler une erreur qui amene a rejeter une trame
            if (Math.random() < 0.5) {
                appendLog("rejet-trame-perdue", dataFrame);
                dataFrame = super.readFrame();
            } else {
                appendLog("rejete-trame-corrompue", dataFrame);
                if (dataFrame.data.length() > 0) {
                    // On corromp la partie qui contient les donnees
                    dataFrame.data.set(0, (byte) (Math.random() * 255));
                } else {
                    dataFrame.type = DataFrame.TYPE_CONNECTION;
                }
            }
            // Pour le formmatage dans la console
            appendLog("--->", dataFrame);
        } else {
            //appendLog("recoit", dataFrame);
        }
        return dataFrame;
    }

    /**
     * Meme approche que dans readFrame()
     *
     * Utile pour simuler lorsqu'il y a un probleme avec les donnees depuis la source et observer le comportement du receuveur
     *
     * @param dataFrame la trame que l'on prepare a envoyer
     * @throws IOException erreur lors du traitement des donnees (java)
     */
    @Override
    public void writeFrame(DataFrame dataFrame) throws IOException {
        if (dataFrame.type != DataFrame.TYPE_CONNECTION && dataFrame.type != DataFrame.TYPE_END && Math.random() < ERROR_RATE) {
            if (Math.random() < 0.5) {
                appendLog("envoi-trame-perdue", dataFrame);
                return;
            } else {
                appendLog("envoi-trame-corrompue", dataFrame);
                if (dataFrame.data.length() > 0) {
                    // Corrompre une COPIE des donnees : le Buffer est partage avec la fenetre
                    // de l'emetteur, le modifier en place corromprait aussi les retransmissions.
                    Buffer corrupted = new Buffer(dataFrame.data.toBytes());
                    corrupted.set(0, (byte) (Math.random() * 255));
                    dataFrame.data = corrupted;
                } else {
                    // Meme chose que dans readFrame()
                    dataFrame.type = DataFrame.TYPE_CONNECTION;
                }

            }
        }
        super.writeFrame(dataFrame);
    }
}
