package in.vivek.gateflow.API_Management_Service.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor   // automatic constructor making where needed
public class HealthService {

    public final JdbcTemplate jdbcTemplate;

    public String gethealth() {

        String databaseStatus = "Down";

        try{
            Integer result = jdbcTemplate.queryForObject("SELECT 1" , Integer.class);

            if(Integer.valueOf(result) == 1){
                databaseStatus = "Up";
            }

        }
        catch(Exception e){
            System.out.println("My SQL health check failed" + e.getMessage());
        }

        return databaseStatus;


    }
}
