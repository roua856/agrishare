package tn.itbs.donneespartagees.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
public class ProcessedEvent {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "event_id", unique = true, nullable = false)
	private String eventId;
	
	@Column(name = "processed_at")
	private LocalDateTime processedAt;
}