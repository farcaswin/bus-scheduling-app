package agency.persistence.jdbc;

import agency.persistence.IOfficePersonRepository;
import agency.persistence.IReservationRepository;
import agency.persistence.ITripRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

@Configuration
public class RepositoryConfig {

    @Bean
    @Qualifier("dbProperties")
    public Properties dbProperties() {
        Properties properties = new Properties();
        try {
            properties.load(new FileReader("D:/Facultate/AN2/SEM2/MPP/mpp-proiect-java-farcaswin/AgencyServer/src/main/resources/agencyserver.properties"));
            return properties;
        } catch (IOException e) {
            throw new RuntimeException("Cannot load properties file", e);
        }
    }

    @Bean
    @Primary
    public IOfficePersonRepository officePersonRepositoryBean(@Qualifier("dbProperties") Properties properties) {
        return new OfficePersonRepository(properties);
    }

    @Bean
    @Primary
    public IReservationRepository reservationRepositoryBean(@Qualifier("dbProperties") Properties properties) {
        return new ReservationRepository(properties);
    }

    @Bean
    @Primary
    public ITripRepository tripRepositoryBean(@Qualifier("dbProperties") Properties properties) {
        return new TripRepository(properties);
    }
}