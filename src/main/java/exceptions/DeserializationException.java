package exceptions;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 *
 * Class DeserializationException
 *
 * Exception personnalise lors de la deserialization des donnees (ex : quand on retire le bitstuffing)
 *
 */
public class DeserializationException extends Exception {

    private static final long serialVersionUID = 1L; // On recommande cette valeur ici : (ajouter la source)

    // Pour afficher un message personnalise lors de l'erreur
    public DeserializationException(String msg) {
        super(msg);
    }

}

