package it.corsospring;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;



@SpringBootApplication(scanBasePackages = "it.corsospring")
@EnableScheduling
public class NegozioApplication extends SpringBootServletInitializer {
	
	@Bean
	public CommandLineRunner verificaGestore(ApplicationContext context) {
	    System.out.println("COMMAND LINE RUNNER ESEGUITO");

	    return args -> {
	        System.out.println("GESTORE PRESENTE: " +
	            context.containsBean("gestoreEccezioni"));
	    };
	}

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(NegozioApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(NegozioApplication.class, args);
    }
    
}