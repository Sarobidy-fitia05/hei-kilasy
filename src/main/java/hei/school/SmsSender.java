package hei.school;

/**
 * Envoi de SMS. La notation ne dépend que de cette interface :
 * changer de fournisseur = écrire une autre implémentation, sans toucher à la notation.
 */
public interface SmsSender {

    void send(String phoneNumber, String message);
}