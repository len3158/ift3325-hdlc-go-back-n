package crc;

// Peut etre convertire cette classe buffer en classe "trame" pour eviter la confusion

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * @author : Lenny SIEMENI
 * @author : Mathieu MATOS
 *
 * Class Buffer.java
 */
// Comme vu en cours, chaque entite source a un buffer de la derniere trame envoyee
// On essaie de faire le meme comportement ici a l'aide d'une pile mais qu'on ne peut pas depiler
public class Buffer implements Iterable<Byte> {

    private ArrayList<Byte> buffer = new ArrayList<>();

    // Constructeur par defaut
    public Buffer() {
    }

    public Buffer(byte[] byteData) {
        push(byteData);
    }

    // On peut aussi inserer des donnees seulement entre un certain intervalle
    // Comme la partie data par exemple ou le crc dans la trame entre les positions x et y-1
    public Buffer(byte[] byteData, int start, int end) {
        push(byteData, start, end);
    }

    // Extraire un sous-ensemble de donnees dans le buffer dont l'encodage par defaut est utf-8
    // Puis l'inserer dans le buffer
    public Buffer(String s) {
        try {
            push(s.getBytes("UTF-8"));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    // Ajoute des donnees dans la trame 1 byte a la fois
    public void push(byte byteData) {
        buffer.add(byteData);
    }

    // permet d'inserer des donnees dans la trame byte par byte (de taille d'un byte) mais plusieurs fois directement
    public static Buffer pushMultiple(byte byteData, int times) {
        Buffer buffer = new Buffer(); // Declaration implicite de type buffer vide
        buffer.allocate(times); // On a pas encore recu de donnees a mettre dans la trame, mais on attribue deja un espace memoire
        // pret a recevoir des donnees. Utile lorsque l'on parse les fichiers texte
        for (int i = 0; i < times; i++) {
            buffer.push(byteData);
        }
        return buffer;
    }

    // Permet d'ajouter plusieurs bytes de longueur variable dans la trame
    public void push(byte[] byteData) {
        push(byteData, 0, byteData.length);
    }

    // Permet d'ajouter des donnees entre certaines positions specifiques dans la trame
    public void push(byte[] byteData, int start, int end) {
        allocate(end - start);
        for (int i = start; i < end; i++) {
            push(byteData[i]);
        }
    }

    // Au cas ou on doit copier qqchose qui n'est pas un type byte (comme les data)
    public void push(Buffer buffer) {
        buffer.castToBuffer(this);
    }

    // Accesseurs et setteurs, pour la securite
    public void set(int index, byte val) {
        buffer.set(index, val);
    }

    public byte get(int index) {
        return buffer.get(index);
    }

    public byte first() {
        return buffer.get(0);
    }

    public byte last() {
        return buffer.get(length() - 1);
    }

    // On peut pas iterer sur les buffer par defaut, on cree donc un iterateur pour dire que
    // Un objet de type byte peut etre iterable
    public Iterator<Byte> iterator() {
        return buffer.iterator();
    }

    // Get length, fonction utilitaire parce que j'en avait marre de me faire avoir a utiliser length
    // au lieu de size
    public int length() {
        return buffer.size();
    }

    // Allouer de l'espace avant d'ajouter des donnees, comme dit plus haut
    // Si on ne sait pas ce qu'on va mettre dans le buffer
    public void allocate(int size) {
        buffer.ensureCapacity(buffer.size() + size);
    }

    // Convertir un tableau de byte en une une trame (de type buffer)
    public byte[] toBytes() {
        byte[] buf = new byte[length()];
        for (int i = 0; i < buf.length; i++) {
            buf[i] = buffer.get(i);
        }
        return buf;
    }

    // Au cas ou on doit copier qqchose qui n'est pas un type byte directement
    public void castToBuffer(Buffer target) {
        target.allocate(length());
        for (byte byteData : this) {
            target.push(byteData);
        }
    }

    // Utilitaire permettant de tronquer un byte de donnees notemment lorsqu'il faut recouper les donnees (enonce)
    public Buffer cut(int start, int end) {
        // On peut tronquer un byte de taille variable
        // Peut cause des problemes avec l'alignement des donnees, a chequer le comportement
        Buffer buffer = new Buffer();
        buffer.allocate(end - start);
        for (int i = start; i < end; i++) {
            buffer.push(get(i));
        }
        return buffer;
    }

    public void writeTo(DataOutputStream out) throws IOException {
        for (byte byteData : this) {
            out.writeByte(byteData);
        }
    }

    // Reimplementation de equals car nos bytes ne sont pas directement comparables
    // Une sequence de bit est egale a une autre si : elles ont meme longueur et les
    // comparaisons bit a bit sont identiques ((X AND Y) = X = Y )
    @Override
    public boolean equals(Object obj) {
        // Reflexivite
        if (obj == this) {
            return true;
            // L'objet n'est pas instance de buffer mais peut quand meme avoir la meme sequence de bit
        } else if (obj instanceof byte[]) {
            byte[] bytes = (byte[]) obj;
            // Longueur
            if (bytes.length != length()) {
                return false;
            }
            for (int i = 0; i < length(); i++) {
                // Comparaison bit a bit
                if (bytes[i] != get(i)) {
                    return false;
                }
            }
            return true;
            // Meme chose mais avec deux objets instances de la classe Buffer
        } else if (obj instanceof Buffer) {
            Buffer buf = (Buffer) obj;
            if (buf.length() != length()) {
                return false;
            }
            for (int i = 0; i < length(); i++) {
                if (buf.get(i) != get(i)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}