package thriftit.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ThriftCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThriftCoreApplication.class, args);
    }

}
