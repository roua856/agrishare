package tn.itbs.donneespartagees.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "agrishare.producteurs.exchange";
	public static final String ROUTING_KEY = "producteur.event";
	public static final String QUEUE = "donnees.producteur.queue";
	public static final String DLX = "agrishare.dlx";
	public static final String DLQ = "donnees.producteur.dlq";
	public static final String DLQ_ROUTING_KEY = "donnees.producteur.dead";

	@Bean
	public TopicExchange producteurExchange() {
		return new TopicExchange(EXCHANGE, true, false);
	}

	@Bean
	public DirectExchange deadLetterExchange() {
		return new DirectExchange(DLX, true, false);
	}

	@Bean
	public Queue producteurQueue() {
		return QueueBuilder.durable(QUEUE)
				.withArgument("x-dead-letter-exchange", DLX)
				.withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
				.build();
	}

	@Bean
	public Queue deadLetterQueue() {
		return new Queue(DLQ, true, false, false);
	}

	@Bean
	public Binding binding() {
		return BindingBuilder.bind(producteurQueue()).to(producteurExchange()).with(ROUTING_KEY);
	}

	@Bean
	public Binding deadLetterBinding() {
		return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ_ROUTING_KEY);
	}

	@Bean
	public MessageConverter messageConverter() {
		return new JacksonJsonMessageConverter();
	}
}