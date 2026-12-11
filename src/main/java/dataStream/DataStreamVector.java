package dataStream;

import crc.Buffer;

import java.util.ArrayList;
import java.lang.Iterable;
import java.util.Iterator;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * Classe DataStreamVector
 *
 * Gere les opérations usuelles de notre structure de donnée (imite le comportement d'une pile)
 * On retrouve les operations d'insertion, longueur, un iterator car nos donnees sont de type primitif sans possibilite
 * pour java de savoir comment comparer, compter...
 * On retrouve le padding, cut() pour et cutMultipleHuit() pour diviser le vecteur de bits de la longueur voulue
 * ou bien de multiple de huit
 *
 */

public class DataStreamVector implements Iterable<Boolean> {

    private ArrayList<Boolean> bits;

    // Constructeur par défaut
    public DataStreamVector() {
        bits = new ArrayList<>();
    }

    // Constructeur permettant de construire un vecteur de bits de la taille que l'on veut
    public DataStreamVector(int size) {
        bits = new ArrayList<>(size);
    }

    /**
     * Nombre de bits dans le vecteur
     *
     * @return la taille du vecteur de bit
     */
    public int length() {
        return bits.size();
    }

    // Comme explique dans le rapport, la trame comme les vecteurs de bits utilisent
    // Une pile pour inserer les donnees
    /**
     * Insere un bit dans le vecteur
     *
     * @param bit le bit a inserer
     */
    public void push(boolean bit) {
        bits.add(bit);
    }

    /**
     *
     * Insere plusieurs bits dans le vecteur
     *
     * @param bit le bit a inserer
     * @param times nombre de fois que l'on souhaite inserer le bit
     */
    public void push(boolean bit, int times) {
        for (int i = 0; i < times; i++) {
            push(bit);
        }
    }

    /**
     * Insere un tableau (ou bien un bit a cause du ... stackOverflow pour eviter de dupliquer le code) de bits dans le vecteur
     *
     * @param bits le vecteur ou la liste de bit a inserer
     */
    public void push(boolean... bits) {
        for (boolean bit : bits) {
            push(bit);
        }
    }

    /**
     * A partir d'un vecteur de bit passe en parametre, permet de retranscrire directement en type bit
     * Et de l'inserer dans le vecteur
     *
     * @param bits le vecteur de type DataStreaVector a inserer
     */
    public void push(DataStreamVector bits) {
        for (boolean bit : bits) {
            push(bit);
        }
    }

    /**
     * A partir d'un octet de donnees, insere le byte dans le vecteur de bits
     * Les trois points (...) permettent d'accepter des objets de type byte sous n'importe qu'elle forme (0,
     * byte array ou plusieurs byte)
     * permet de ne pas avoir recourt a la surcharge de methodes
     * @param bytes le vecteur de bytes a inserer
     */
    public void push(byte... bytes) {
        push(DataStreamVector.bufferToByte(bytes));
    }

    /**
     * Inserer les bits issus d'un buffer dans le vecteur de bit
     *
     * @param buffer le vecteur de bytes de type Buffer a inserer
     */
    public void push(Buffer buffer) {
        push(DataStreamVector.bufferToByte(buffer));
    }

    /**
     * Accesseur qui retourne le bit a une certaine position
     *
     * @param index la position a laquelle on veut obtenir l'information
     * @return le bit cherche a la position de l'index passe en parametre
     */
    public boolean get(int index) {
        return bits.get(index);
    }

    /**
     * Set la valeur du bit a une certaine position
     *
     * @param index la position a laquelle on veut changer la valeur du bit
     * @param bit la valeur que l'on veut mettre a la place du bit recherche
     *
     */
    public void set(int index, boolean bit) {
        bits.set(index, bit);
    }

    /**
     *
     * Tronque un vecteur pour qu'il soit d'une certaine longueur specifique
     *
     * @param length la longueur de la sequence que l'on veut couper
     */
    public void cut(int length) {
        bits.subList(length, bits.size()).clear();
    }

    /**
     * Tronque un vecteur pour que sa longueur soit un multiple de 8
     *
     */
    public void cutMultipleHuit() {
        cut(length() - length() % 8);
    }

    /**
     * Ajoute un padding aux donnees d'un vecteur de donnees pour que celui-ci est une longueur
     * qui soit un multiple de x bits voulus
     *
     * @param bits le nombre de bits que le nouveau vecteur va porter
     * @return paddedVector
     */
    public DataStreamVector addPadding(int bits) {
        DataStreamVector paddedVector = new DataStreamVector(bits);
        // bits - length() va nous donner le nombre de bits que l'on doit ajouter au vecteur
        // pour obtenir la longueur voulue
        for (int i = 0; i < bits - length(); i++) {
            paddedVector.push(false);
        }
        paddedVector.push(this);
        return paddedVector;
    }

    /**
     *  Puisque nous manipulons des objets primitifs, il faut creer un iterateur pour pouvoir se
     *  deplacer de bits en bits
     */
    public Iterator<Boolean> iterator() {
        final int size = bits.size();
        return new Iterator<Boolean>() {
            private int count = 0;

            public boolean hasNext() {
                return count < size;
            }
            // Iterateur compte le nombre de bits qu'il y a dans un vecteur de bits
            public Boolean next() {
                return bits.get(count++);
            }
        };
    }

    /**
     * Cree un vecteur de bit a partir d'un array de bytes d'offset variable
     *
     * @param buffer les donnees en provenance d'un buffer a convertir en type byte
     * @param start indice de debut dans le buffer
     * @param end   indice de fin de la sequence de bytes
     * @return un vecteur de byte dont les bits sont regroupes en octet
     */
    public static DataStreamVector bufferToByte(byte[] buffer, int start, int end) {
        DataStreamVector byteVector = new DataStreamVector((end - start) * 8); //Multiple de 8
        for (int i = start; i < end; i++) {
            for (int j = 0; j < 8; j++) {
                if ((buffer[i] & (1 << j)) == (1 << j)) {
                    byteVector.push(true);
                } else {
                    byteVector.push(false);
                }
            }
        }
        return byteVector;
    }

    /**
     * Cree un vecteur de bit a partir d'un array de bytes
     * Cette methode est due a notre implementation, meme si en toute logique, on manipule des bits
     * On convertit le buffer en type pour pouvoir etre manipule ensuite (ex. avec CRC, trame, etc...)
     *
     * @param buffer les donnees du buffer a convertir
     * @return le buffer convertit en byte
     */
    public static DataStreamVector bufferToByte(byte[] buffer) {
        return bufferToByte(buffer, 0, buffer.length);
    }

    /**
     * Cree un vecteur de bit a partir du buffer d'offset variable
     * Meme principe que la methode du dessus, mais cette fois-ci avec le contenu du buffer au complet que
     * l'on tronque dans un intervalle
     * @param buffer les donnees du buffer a convertir
     * @param start indice de debut dans le buffer
     * @param end   indice de fin de la sequence de bytes
     * @return vecteur de bit en byte brut
     */
    public static DataStreamVector bufferToByte(Buffer buffer, int start, int end) {
        DataStreamVector bv = new DataStreamVector((end - start) * 8); // Multiple de 8
        for (int i = start; i < end; i++) {
            for (int j = 0; j < 8; j++) {
                if ((buffer.get(i) & (1 << j)) == (1 << j)) {
                    bv.push(true);
                } else {
                    bv.push(false);
                }
            }
        }
        return bv;
    }

    /**
     * Cree un vecteur de bit a partir du buffer d'offset fixe
     * Meme principe que la methode du dessus, mais cette fois-ci avec le contenu du buffer au complet que
     * l'on tronque dans un intervalle fixe
     * @param buffer les donnees du buffer a convertir
     * @return vecteur de byte
     */
    public static DataStreamVector bufferToByte(Buffer buffer) {
        return bufferToByte(buffer, 0, buffer.length());
    }

    /**
     * Methode de conversion d'un objet en sequence de bytes
     *
     * @return un vecteur de bit de type byte
     */
    public byte[] toBytes() {
        int bufferSize = bits.size() / 8;
        if (bits.size() % 8 != 0)
            bufferSize++;
        byte[] bytes = new byte[bufferSize];
        for (int i = 0; i < bits.size(); i++) {
            boolean bit = get(i);
            if (bit) {
                int byteIndex = i / 8;
                int byteOffset = i % 8;
                // System.out.println(byteIndex + " " + byteOffset);
                bytes[byteIndex] |= (1 << byteOffset);
            }
        }
        return bytes;
    }

    /**
     * Convertit un flux de donnees en un objet de type buffer avec padding
     * @return un vecteur de bit de type byte, permettra par exemple d'etre envoye par la source (apres CRC, Stuffing etc)
     */
    public Buffer toBuffer() {
        return new Buffer(toBytes());
    }

    /**
     * Cast une chaine de caractere en un vecteur de bit
     *
     * @param string La chaine de caractere a convertir en bit
     * @return un vecteur de bits
     */
    public static DataStreamVector stringToBit(String string) {
        DataStreamVector bitVector = new DataStreamVector(string.length());
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c == '0') {
                bitVector.push(false);
            } else if (c == '1') {
                bitVector.push(true);
            } else {
                throw new IllegalArgumentException("Les caracteres de la chaine doivent etre encodes en UTF-8 et doivent avoir comme valeur '0' ou '1' ");
            }
        }
        return bitVector;
    }

    /**
     * Convertit un vecteur de bits en une chaine explicite de bits mais sous leur forme de chaine de caractere
     * Utile pour reconvertir les bits en texte et pour les logs
     * @return Vecteur de bit encode en chaine de caractere
     */
    public String stringToBit() {
        StringBuilder string = new StringBuilder();
        for (Boolean bit : this) {
            string.append(bit ? "1" : "0");
        }
        return string.toString();
    }

    // Redefinition de equals car java ne sait pas comment comparer un objet de cette classe
    // On considere que deux DataStreamVector son egaux si ils ont meme longueur et tous leurs bits sont
    // identiques
    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else if (obj instanceof DataStreamVector) {
            DataStreamVector other = (DataStreamVector) obj;
            if (length() != other.length()) {
                return false;
            }
            for (int i = 0; i < length(); i++) {
                if (get(i) != other.get(i)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    // Permet d'afficher le vecteur de bit sous forme de chaine de caractere lisible
    @Override
    public String toString() {
        return String.format("BitVector(%s)", stringToBit());
    }
}