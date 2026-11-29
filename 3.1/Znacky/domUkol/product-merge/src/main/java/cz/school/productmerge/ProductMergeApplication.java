package cz.school.productmerge;

import cz.school.productmerge.config.DataProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DataProperties.class)
public class ProductMergeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductMergeApplication.class, args);
    }
}
