package tn.itbs.producteurs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient

@SpringBootApplication
public class ProducteursServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProducteursServiceApplication.class, args);
	}

}
