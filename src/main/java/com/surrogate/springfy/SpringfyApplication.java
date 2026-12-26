package com.surrogate.springfy;

/*import lombok.Getter;*/
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/*import org.springframework.context.ConfigurableApplicationContext;*/
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication
@EnableAsync
public class SpringfyApplication {
    //Todo lo que esta comentado puede servir para despues hacer una linda conexion con java fx:D
/*@Getter
    private static ConfigurableApplicationContext context;*/
    public static void main(String[] args) {
/*        context =*/

        SpringApplication.run(SpringfyApplication.class, args);
      /*  Application.launch(ApplicationFx.class,args);*/

}


}
