package com.campusmarketplace.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;

@SpringBootApplication
@EnableJpaAuditing
public class MarketplaceApplication {

	public static void main(String[] args) throws SQLException {
		SpringApplication.run(MarketplaceApplication.class, args);

	}

}
