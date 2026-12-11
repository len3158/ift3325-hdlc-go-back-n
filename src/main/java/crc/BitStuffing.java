package crc;

import dataStream.DataStreamVector;

/**
 * @author  : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * class BitStuffing
 *
 * Gere l'encodage et le decodage du BitStuffing
 *
 */
public class BitStuffing {
    private static final int NUMBER_OF_CONSECUTIVE_ONES = 5; // Nombre de '1' pour bit stuffing (0111110)

    /**
     * Methode qui encode le bit stuffing comme vu dans le cours
     * Lorsque l'on observe 5 bits a '1' dans une sequence a transmettre, on insere un '0'
     *
     * @param toTransmitSeq vecteur de bit a encoder
     * @return encodedSeq
     */
    public static DataStreamVector encodeBitStuffing(DataStreamVector toTransmitSeq) {
        DataStreamVector encodedSeq = new DataStreamVector();
        int numberOfOnesSeen = 0;
        for (boolean bit : toTransmitSeq) {
            // Si bit a '1', incrmenter le compteur de 1 vus
            if (bit) {
                numberOfOnesSeen++;
            } else {
                //Sinon reinitialiser le compteur a 0
                numberOfOnesSeen = 0;
            }

            encodedSeq.push(bit);

            // Si le compteur atteint le NUMBER_OF_CONSECUTIVE_ONES, inserer un '0', reset le compteur
            // On obtient bien la sequence '0111110'
            if (numberOfOnesSeen == NUMBER_OF_CONSECUTIVE_ONES) {
                numberOfOnesSeen = 0;
                encodedSeq.push(false);
            }
        }
        return encodedSeq;
    }

    /**
     * Decoder une sequence recue qui contient peut etre du bit Stuffing
     *
     * @param encodedSeq Vecteur de bit encode
     * @return decodedSeq
     */
    public static DataStreamVector decodeBitStuffing(DataStreamVector encodedSeq) {
        DataStreamVector decodedSeq = new DataStreamVector();
        int numberOfOnesSeen = 0;
        for (boolean bit : encodedSeq) {
            // Si le nombre de '1' comptes == NUMBER_OF_CONSECUTIVE_ONES, on skip automatiquement le prochain bit
            // Puisque c'est forcemment le 0 introduit par le BitStuffing
            // On reinitialise le compteur
            if (numberOfOnesSeen == NUMBER_OF_CONSECUTIVE_ONES && !bit) {
                numberOfOnesSeen = 0;
            } else {
                decodedSeq.push(bit);

                // Si le bit est a '1' on incremente
                if (bit) {
                    numberOfOnesSeen++;
                } else {
                    // Sinon on reinitialise
                    numberOfOnesSeen = 0;
                }
            }
        }
        return decodedSeq;
    }
}