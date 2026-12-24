package tn.itbs.producteurs.services;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.itbs.producteurs.config.RabbitConfig;
import tn.itbs.producteurs.entities.Producteur;
import tn.itbs.producteurs.events.ProducteurEvent;
import tn.itbs.producteurs.events.TypeEvenement;

@Service
public class ProducteurEventPublisher {

	private static final Logger log = LoggerFactory.getLogger(ProducteurEventPublisher.class);

	@Autowired
	private RabbitTemplate rabbitTemplate;

	public void publier(TypeEvenement type, Producteur producteur) {
		ProducteurEvent evt = new ProducteurEvent();
		evt.setEventId(UUID.randomUUID().toString());
		evt.setVersion(1);
		evt.setType(type);
		evt.setProducteurId(producteur.getId());
		evt.setStatut(producteur.getStatut() != null ? producteur.getStatut().name() : null);
		evt.setRole(producteur.getRole() != null ? producteur.getRole().name() : null);
		evt.setConsentement(producteur.getConsentement());
		evt.setOccurredAt(Instant.now().toString());
		try {
			rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, evt);
			log.info("Événement {} publié pour le producteur {}", type, producteur.getId());
		} catch (AmqpException e) {
			// Le changement est deja enregistre ; DonneesPartagees pourra se rattraper avec /synchroniser
			log.error("Échec de publication de l'événement {} : {}", type, e.getMessage());
		}
	}
}