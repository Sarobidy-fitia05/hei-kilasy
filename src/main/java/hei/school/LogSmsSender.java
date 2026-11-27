package hei.school;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Fournisseur SMS simulé : écrit le SMS dans les logs.
 * Pour simuler une panne : lancer avec --kilasy.sms.simulate-failure=true
 */
@Component
public class LogSmsSender implements SmsSender {

    @Value("${kilasy.sms.simulate-failure:false}")
    private boolean simulateFailure;

    @Override
    public void send(String phoneNumber, String message) {
        if (simulateFailure) {
            throw new IllegalStateException("Fournisseur SMS indisponible (panne simulée)");
        }
        System.out.println("[SMS] " + phoneNumber + " : " + message);
    }
}