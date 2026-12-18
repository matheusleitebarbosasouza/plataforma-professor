
package plataforma.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class FeedbackRegistradoListener {

    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT
    )
    public void receber(
            FeedbackRegistradoEvent evento) {

        System.out.println(
            "Novo feedback registrado!\n"
            + "Professor: " + evento.professorId() + "\n"
            + "Avaliação: " + evento.avaliacaoId() + "\n"
            + "Feedback: " + evento.feedbackId()
        );
    }
}


