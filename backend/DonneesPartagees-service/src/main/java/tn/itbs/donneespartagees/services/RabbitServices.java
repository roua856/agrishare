package tn.itbs.donneespartagees.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.itbs.donneespartagees.config.RabbitConfig;
import tn.itbs.donneespartagees.entities.ProcessedEvent;
import tn.itbs.donneespartagees.entities.Visibilite;
import tn.itbs.donneespartagees.events.ProducteurEvent;
import tn.itbs.donneespartagees.repositories.ProcessedEventRepository;
import java.time.LocalDateTime;

@Component
public class RabbitServices {

	private static final Logger log = LoggerFactory.getLogger(RabbitServices.class);

	@Autowired
	private JeuDonneesService jeuDonneesService;
	@Autowired
	private ProcessedEventRepository processedEventRepository;

	@RabbitListener(queues = RabbitConfig.QUEUE)
	@Transactional
	public void recevoir(ProducteurEvent evt) {
		if (evt.getEventId() == null || evt.getProducteurId() == null) {
			throw new IllegalArgumentException("Message invalide : eventId et producteurId sont requis");
		}
		if (evt.getVersion() != 1) {
			throw new IllegalArgumentException("Version d'événement non supportée : " + evt.getVersion());
		}
		// Idempotence : un evenement deja traite est ignore
		if (processedEventRepository.existsByEventId(evt.getEventId())) {
			log.info("Événement {} déjà traité, ignoré", evt.getEventId());
			return;
		}
		// Si le producteur n'est pas actif, tout devient PRIVE
		Visibilite niveau = "ACTIF".equals(evt.getStatut()) ? evt.getConsentement() : Visibilite.PRIVE;
		jeuDonneesService.appliquerConsentement(evt.getProducteurId(), niveau);

		ProcessedEvent traite = new ProcessedEvent();
		traite.setEventId(evt.getEventId());
		traite.setProcessedAt(LocalDateTime.now());
		processedEventRepository.save(traite);
		log.info("Événement {} ({}) traité pour le producteur {} : niveau {}",
				evt.getEventId(), evt.getType(), evt.getProducteurId(), niveau);
	}
}