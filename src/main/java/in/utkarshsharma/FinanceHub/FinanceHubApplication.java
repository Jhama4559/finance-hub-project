package in.utkarshsharma.FinanceHub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling // spring registers a processor that scans every bean for @Scheduled
@SpringBootApplication
public class FinanceHubApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinanceHubApplication.class, args);
	}

}
