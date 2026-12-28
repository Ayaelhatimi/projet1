package ma.formation.jms.kafkabroker.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.formation.jms.kafkabroker.model.Commande;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommandeProducer {
    private final KafkaTemplate<String, Commande> kafkaTemplate;

    public void envoyerCommande(Commande commande) {
        kafkaTemplate.send("commandes", commande.getId(), commande)
            .whenComplete((resultat, erreur) -> {
                if (erreur != null) {
                    log.error("Échec de publication de la commande {}", commande.getId(), erreur);
                } else {
                    log.info("Commande envoyée : {} (partition {}, offset {})",
                            commande, resultat.getRecordMetadata().partition(),
                            resultat.getRecordMetadata().offset());
                }
            });
    }
}
