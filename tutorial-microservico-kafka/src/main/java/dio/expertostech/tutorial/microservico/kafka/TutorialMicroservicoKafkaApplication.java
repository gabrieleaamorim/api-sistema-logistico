package dio.expertostech.tutorial.microservico.kafka;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@EnableMongoRepositories(basePackages = "dio.expertostech.tutorial.microservico.kafka.adapter.out.persistence")@SpringBootApplication
public class TutorialMicroservicoKafkaApplication {

	public static void main(String[] args) {
		SpringApplication.run(TutorialMicroservicoKafkaApplication.class, args);
	}	
}