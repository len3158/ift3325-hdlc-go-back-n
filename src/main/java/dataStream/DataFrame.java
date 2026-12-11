package dataStream;

import crc.Buffer;
import crc.PolynomialGenerator;
import crc.BitStuffing;
import exceptions.CRCExecption;
import exceptions.DeserializationException;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * Classe DataFrame
 *
 * Gere le traitement sur le format des trames, la serialisation et deserialisation des donnees
 * dans la trame, l'appel au fonctions de bitStuffing
 *
 */

public class DataFrame {

    //Definitions statiques des proprietees de trames
    public static final byte TYPE_INFO = (byte) 'I';
    public static final byte TYPE_CONNECTION = (byte) 'C';
    public static final byte TYPE_ACKNOWLEDGE = (byte) 'A';
    public static final byte TYPE_REJECT = (byte) 'R';
    public static final byte TYPE_END = (byte) 'F';
    public static final byte TYPE_POLL = (byte) 'P';
    public static final byte FRAME_FLAG = Byte.parseByte("01111110", 2);
    public static int MTU = 64; //au final on en a pas besoin, mais utilise a des fins indicatrices
    public byte type; // Information sur le type de trame
    public byte num; // Information sur le numero de la trame
    public Buffer data; // Les donnees contenues dans une trame
    public DataStreamVector crc;   // La partie contenant le CRC


    // Constructeur d'un trame normalment constituee comme dans l'enonce
    private DataFrame(int type, int num, Buffer data) {
        this.type = (byte) type;
        this.num = (byte) num;
        this.data = data;
        this.crc = PolynomialGenerator.PolynomialGenerator((byte) type, (byte) num, data).addPadding(16); //Le vecteur doit etre initialise avec des valeurs (vu sur studium)
        //d'ou le addPadding(16) qui represente le bit shifting. Sinon on aurait que des 0 au depart.
        if (this.crc.length() > 16) {
            throw new IllegalStateException("Le CRCExecption ne doit pas depasser 16 bits. (Recu : " + this.crc.length()+" bits");
        }
    }

    // Trame contenant uniquement le type et le numero
    private DataFrame(int type, int num) {
        this(type, num, new Buffer());
    }

    // Trame utilise pour les polls et REJ
    private DataFrame(int type) {
        this(type, 0);
    }

    // Constructeur par defaut
    private DataFrame() {
    }

//------------------------------------------------------------------
    //Section contenant les trames utilitaires gerant la connection, acquitement, info, poll et fin de transmission

    public static DataFrame newInfo(int num, Buffer data) {
        return new DataFrame(TYPE_INFO, num, data);
    }

    public static DataFrame connect(int num) {
        return new DataFrame(TYPE_CONNECTION, num);
    }

    public static DataFrame acknowledge(int num) {
        return new DataFrame(TYPE_ACKNOWLEDGE, num);
    }

    public static DataFrame reject(int num) {
        return new DataFrame(TYPE_REJECT, num);
    }

    public static DataFrame endStream() {
        return new DataFrame(TYPE_END);
    }

    public static DataFrame poll() {
        return new DataFrame(TYPE_POLL);
    }
//------------------------------------------------------------------

    /**
     * Serialise les donnees dans le buffer
     * Rappel : |flag|Type+Numero Trame+(Data+bit stuffing+crc)|flag
     * Insere les donnees dans le buffer realise automatiquement le bitStuffing, CRC
     * @return le buffer contenant les donnees serialisees et ayant ete BitStuffed au besoin
     */
    public Buffer serialize() {
        Buffer buffer = new Buffer();
        buffer.push(FRAME_FLAG);
        buffer.push(dataBitStuffing());
        buffer.push(FRAME_FLAG);
        return buffer;
    }

    /**
     * Methode inserant les donnees dans la trame, appele le calcul du CRC et appele le bitStuffing pour
     * ensuite retourner la trame
     *
     * @return un vecteur de bit contenant le bitStuffing
     */
    // Le bit stuffing est tout le reste de la trame : type+num+data+crc
    // Dans l'enonce il est marque que l'ensemble des databits est variable (pas une taille fixe)
    // Il est alors possible que le bit stuffing donne un vecteur qui ne soit pas un multiple de 8
    // Ceci est determine plus bas
    private byte[] dataBitStuffing() {
        Buffer buf = new Buffer();
        buf.push(type);
        buf.push(num);
        buf.push(data);
        buf.push(crc.toBytes());
        DataStreamVector dataStreamVector = DataStreamVector.bufferToByte(buf);
        return BitStuffing.encodeBitStuffing(dataStreamVector).toBytes();
    }

    /**
     * Deserialise les donnees d'un trame encodee
     * Decoupe, decode le type de la trame, appele le CRC et retourne la trame decodee
     * On a besoin de cette fonction pour reafficher les donnees/traiter pour reocnstituer le message recu
     *
     * @param bufferData donnees du buffer a deserialiser
     * @throws DeserializationException erreur lors de la deserialisation (bitStuffing)
     * @throws CRCExecption erreur lors du traitement du CRC
     * @return une trame decode
     */
    public static DataFrame deserialize(Buffer bufferData) throws DeserializationException, CRCExecption {
        if (bufferData.last() != FRAME_FLAG || bufferData.first() != FRAME_FLAG) {
            throw new DeserializationException("Fagnon non valide trouve !");
        }

        //Enleve le bitStuffing dans la Trame et decoupe les donnees en byte (longueur de multiple de 8)
        DataStreamVector stuffedBits = DataStreamVector.bufferToByte(bufferData, 1, bufferData.length() - 1);
        DataStreamVector decodedBits = BitStuffing.decodeBitStuffing(stuffedBits);
        decodedBits.cutMultipleHuit();

        if (decodedBits.length() % 8 != 0) {
            throw new DeserializationException("Impossible de tronquer la longueur du vecteur de bit en un multiple de 8");
        }

        Buffer data = decodedBits.toBuffer();

        DataFrame frame = new DataFrame();
        frame.type = data.get(0);
        frame.num = data.get(1);
        frame.data = data.cut(2, data.length() - 2);
        frame.crc = DataStreamVector.bufferToByte(data, data.length() - 2, data.length());
        // Determine et calcule le CRCExecption avec le vecteur de donnees passe en parametre.
        // Si le CRCExecption ne somme pas a 0, on retourne une erreur
        if (!PolynomialGenerator.polynomialVerification(frame.type, frame.num, frame.data, frame.crc)) {
            throw new CRCExecption();
        }
        return frame;
    }

    /**
     * On a besoin de redefinir equals() pour comparer si deux trames sont identiques. utilise notemment lors de la
     * retransmission de donnees
     * @param obj l'objet a comparer
     * @return booleen si les deux trames sont egales
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else if (obj instanceof DataFrame) {
            DataFrame f = (DataFrame) obj;
            return f.type == type && f.num == num && f.data.equals(data) && f.crc.equals(crc);
        }
        return false;
    }

    //Lorsque l'on process le type de donnees dans la trame, on veut les resultats dans le log
    //ce switch permet de le faire, quel type de trame on analyse, ainsi que quelques autres infos
    @Override
    public String toString() {
        switch (type) {
            case DataFrame.TYPE_ACKNOWLEDGE:
                return String.format("Trame[ACK, %d]", num);
            case DataFrame.TYPE_CONNECTION:
                return String.format("Trame[CONNECTION]");
            case DataFrame.TYPE_END:
                return String.format("Trame[END]");
            case DataFrame.TYPE_INFO:
                return String.format("Trame[INFO, %d, donnees='%s']", num,
                        new String(data.toBytes()).replace("\n", "\\n"));
            case DataFrame.TYPE_POLL:
                return String.format("Trame[POLL]");
            case DataFrame.TYPE_REJECT:
                return String.format("Trame[REJECT, %d]", num);
            default:
                throw new IllegalStateException();
        }
    }

}