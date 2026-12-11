package crc;

import dataStream.DataStreamVector;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 *
 * Classe PolynomialGenerator
 *
 * Gere le calcul du CRC ainsi que la verification du calcul du CRC
 */
public class PolynomialGenerator {

    // Le polynome CRC-CCITT x^16+x^12+x^5+1
    private static final DataStreamVector POLYNOME = DataStreamVector.stringToBit("10001000000100001");

    /**
     * Methode permettant de generer le crc a partir d'un vecteur de donnees et du polynome generateur par XOR
     *
     * @param type le type de la trame en byte
     * @param num le numero de la trame en byte
     * @param data le reste des donnees en byte
     * @return le CRC calcule
     */
    public static DataStreamVector PolynomialGenerator(byte type, byte num, Buffer data) {

        // concatene le type, num, data et les 16 zeros
        DataStreamVector bitVector = new DataStreamVector(data.length() + 4);
        bitVector.push(type);
        bitVector.push(num);
        bitVector.push(data);
        bitVector.push(false, 16); // 16 bits 0

        // L'algorithme comme vu en tp et la source sur studium
        while (bitVector.length() > 16) {
            DataStreamVector temp = new DataStreamVector();
            for (int i = 0; i < POLYNOME.length(); i++) {
                // Ca ne sert pas de faire des manipulations lorsque les bits sont les meme 0XOR0 = 0 et 1XOR1 = 0
                // Ce qui nous interesse, c'est quand il y a une difference
                if (!(bitVector.get(i) == POLYNOME.get(i))) {
                    // XOR donne forcemment 1
                    temp.push(true); // 1
                } else if (bitVector.get(i) == POLYNOME.get(i) && temp.length() > 0) {
                    // le vecteur n'est pas vide et le XOR donne 0 (on considere que 0XORnone = 0)
                    temp.push(false);// 0
                }
            }
            for (int i = POLYNOME.length(); i < bitVector.length(); i++) {
                temp.push(bitVector.get(i));
            }
            bitVector = temp;
        }

        return bitVector;
    }

    /**
     * Methode permetant de verifier par crc un vecteur de bit recu par XOR
     *
     * @param type le type de la trame en byte
     * @param num le numero de la trame en byte
     * @param data le reste des donnees en byte
     * @param crc le crc qui a ete calcule precedemment pour cette trame
     * @return booleen indiquant si le reste est nul ou non
     */
    // Retourne vrai si le reste est 0
    public static boolean polynomialVerification(byte type, byte num, Buffer data, DataStreamVector crc) {

        DataStreamVector bitVector = new DataStreamVector(data.length() + 4);
        bitVector.push(type);
        bitVector.push(num);
        bitVector.push(data);
        bitVector.push(crc);

        // L'algorithme comme vu en tp et la source sur studium
        while (bitVector.length() > 16) {
            DataStreamVector temp = new DataStreamVector();
            for (int i = 0; i < POLYNOME.length(); i++) {
                // Ca ne sert pas de faire des manipulations lorsque les bits sont les meme 0XOR0 = 0 et 1XOR1 = 0
                // Ce qui nous interesse, c'est quand il y a une difference
                if (!(bitVector.get(i) == POLYNOME.get(i))) {
                    // XOR donne forcemment 1
                    temp.push(true); // 1
                } else if (bitVector.get(i) == POLYNOME.get(i) && temp.length() > 0) {
                    // le vecteur n'est pas vide et le XOR donne 0 (on considere que 0XORnone = 0)
                    temp.push(false);// 0
                }
            }
            for (int i = POLYNOME.length(); i < bitVector.length(); i++) {
                temp.push(bitVector.get(i));
            }
            bitVector = temp;
        }

        // Verifies le reste de la division
        for (int i = 0; i < bitVector.length(); i++) {
            if (bitVector.get(i)) {
                // Le reste n'est pas 0 on arrete immediatement
                return false;
            }
        }
        return true;
    }
}