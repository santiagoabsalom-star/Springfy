/*
package com.surrogate.springfy.utils;

import com.surrogate.springfy.SpringfyApplication;
import com.surrogate.springfy.models.DTO.AudioDTO;
import com.surrogate.springfy.repositories.bussines.AudioRepository;
import com.surrogate.springfy.services.bussines.DownloadService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


@Component
@Scope("prototype")
public class ApplicationFx extends Application {
    private DownloadService downloadService;
    private AudioRepository audioRepository;


    @Override
    public void init()  {
        ConfigurableApplicationContext springContext = SpringfyApplication.getContext();

        this.downloadService = springContext.getBean(DownloadService.class);
        this.audioRepository = springContext.getBean(AudioRepository.class);
    }




    @Override
    public void start(Stage primaryStage) throws Exception {
        Ellipse ellipse = new Ellipse(110, 70);
        ellipse.setFill(Color.LIGHTBLUE);
        StackPane stackPane = new StackPane();
        stackPane.getChildren().add(ellipse);

        ObservableList<AudioDTO> observableList = FXCollections.observableArrayList(audioRepository.findAllAudiosMp3());
        ListView<AudioDTO> listView = new ListView<>(observableList);
        stackPane.getChildren().add(listView);



        Scene scene = new Scene(stackPane, 350, 230,
                Color.LIGHTYELLOW);
        primaryStage.setTitle("MyShapes with JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    public static void main(String[] args) {
        launch(args);

    }
}
*/
