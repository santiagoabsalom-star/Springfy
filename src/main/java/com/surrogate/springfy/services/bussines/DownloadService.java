package com.surrogate.springfy.services.bussines;

import com.surrogate.springfy.models.bussines.Audio;
import com.surrogate.springfy.models.peticiones.Response;
import com.surrogate.springfy.repositories.bussines.AudioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.surrogate.springfy.websocket.StreamWebSocketHandler.getDurationSeconds;
import static com.surrogate.springfy.websocket.StreamWebSocketHandler.getFile;


@Service
@Slf4j
public class DownloadService {
    private final AudioRepository audioRepository;
    private final TaskScheduler taskScheduler;
    static final String yturl = "https://www.youtube.com/watch?v=";
    public static final String rutaMp3 = "/home/santi/springfyCloud/mp3/";
    public static final String rutaWav = "/home/santi/springfyCloud/wav/";
    public static final String rutaTemp= "/home/santi/springfyCloud/temp/";
    private final String success;
    private final String error;
    public DownloadService(AudioRepository audioRepository, TaskScheduler taskScheduler,String success,String error) {
        this.audioRepository = audioRepository;
        this.taskScheduler = taskScheduler;
        this.success = success;
        this.error = error;

    }
    ProcessBuilder processBuilder = new ProcessBuilder();
    public Response downloadOnCloud(String videoId) {
        if (audioRepository.existsAudioByAudioId(videoId)) {
            return new Response("error", 409, "El audio ya existe en la nube, no lo descargues devuelta");
        }


        String url = yturl + videoId;

        descargarWav(videoId,url);

        processBuilder.command(
                "yt-dlp",
                "-f", "bestaudio",
                "--no-post-overwrites",
                "--force-ipv4",
                "-P", rutaMp3,
                url
        );


    //Process process = null;
    try {
        //    process = processBuilder.start();
//  BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        //String line;
        //while ((line = reader.readLine()) != null) {
        //  System.out.println(line);
        //}
        processBuilder.start()
                .onExit()
                .thenAccept(process -> {
                    if (process.exitValue() == 0) {
                        try {

                            guardarAudioMp3(videoId);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        log.info("Guardar en mp3 fallo");
                    }
                })
                .join();


    } catch (IOException e) {
        throw new RuntimeException(e);
    }


        return new Response("success", 200, "Guardado en cloud con exito");

    }
    @Async
    protected void descargarWav(String videoId,String url) {

    processBuilder.command(
            "yt-dlp",
            "-x",
            "--audio-format", "wav",
            "-P", rutaWav,
            url
    );

    try {
        processBuilder.start()
                .onExit()
                .thenAccept(process -> {
                    if (process.exitValue() == 0) {
                        try {

                            guardarAudioWav(videoId);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        log.info("YTDLP MODEFOCA FALLO POR CAUSA DE {}", url);
                    }
                });
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}

private final int secondsAfterDownload=5; 
    public Resource downloadOnApp(String videoId,boolean isDownloadedOnCloud) {
        long startTime = System.currentTimeMillis();
        log.info("Intentando descargar el audio con id: {}", videoId);
        if(!isDownloadedOnCloud){
            return sampleOnApp(videoId);
        }
        String path= audioRepository.PathByAudioMp3Id(videoId);

        
        if (path == null) {

            log.error("No se puede obtener el archivo de audio");
            return null;
        } else {
            Path pathfile = Paths.get(path);
            FileSystemResource file = new FileSystemResource(pathfile);
            long stopTime = System.currentTimeMillis();
            log.info("Tiempo en buscar el archivo de audio fue {} ms", (stopTime - startTime));

            return file;
        }

    }
public Resource sampleOnApp(String videoId) {
    File dir= new File(rutaTemp);
    try{
            String url = yturl + videoId;
        processBuilder.command(
                "yt-dlp",
                "-f", "bestaudio",
                "--no-post-overwrites",
                "--force-ipv4",
                "-P", rutaTemp,
                url
        );

        log.info("Intentando descargar el audio desde sampleOnApp con id: {}", url);
            processBuilder.start().onExit().join();
        log.info("El archivo con id ha sido descargado con exito {}", videoId);

            return new FileSystemResource(buscarAudioMp3(dir, videoId));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
        taskScheduler.schedule(()->CronFileDelete(videoId), Instant.now().plusSeconds(secondsAfterDownload) );
        }

}
private void CronFileDelete(String videoId) {
        log.info("CronFileDelete despues de {} segundos  [{}]",secondsAfterDownload, videoId);
        try {

            File file = buscarAudioTemp(new File(rutaTemp), videoId);
            if (!file.delete()) {
                log.error("Error al eliminar el archivo de audio");
            }
        }catch (Exception e) {
            log.error("Error al eliminar el archivo de audio {}", e.getMessage());
        }
}
    private void guardarAudioMp3(String videoId) throws IOException {
        File file = buscarAudioMp3(new File(rutaMp3), videoId);
        if (file == null) {
            log.error("Error guardando audio");
        } else {
            String rutaAudio = file.getAbsolutePath();
            String nombre = file.getName();
            Audio audio = new Audio();

            audio.setPath(rutaAudio);
            audio.setNombreaudio(nombre);
            audio.setFechaDescargado(LocalDateTime.now());
            audio.setAudioId(videoId);
            audio.setTipo("mp3");
            audioRepository.save(audio);
        }


    }


    private void guardarAudioWav( String videoId) throws IOException {
        File file= buscarAudioWav(new File(rutaWav), videoId);
        if (file == null) {
            log.error("Error guardando audio");
        }
        else {
            String rutaAudio = file.getAbsolutePath();
            String nombre = file.getName();
            Audio audio = new Audio();
            audio.setPath(rutaAudio);
            audio.setNombreaudio(nombre);
            audio.setDuration((int ) getDurationSeconds(file));
            audio.setAudioId(videoId);
            audio.setTipo("wav");
            audioRepository.save(audio);
        }
    }

    //Para implementar despues
    public Response eliminarOnCloud(String videoId){
        if(buscarAudioMp3(new File(rutaMp3), videoId).delete() && buscarAudioWav(new File(rutaWav), videoId).delete()){
            audioRepository.delete(audioRepository.findByAudioMp3Id(videoId));
            return new Response(success, 200, "Mp3 eliminado");
        }
        return new Response(error,500, "No se ha podido eliminar el archivo de audio");

    }
    private File buscarAudioWav(final File carpeta, String videoId)  {
        return getFile(carpeta,videoId,log);
    }
    private File buscarAudioTemp(final File carpeta, String videoId)  {
        return getFile(carpeta,videoId,log);
    }
    private File buscarAudioMp3(final File carpeta, String videoId) {


        // se puede optimizar con un hashmap, tipo clave valor, clave=videoId, valor=File ... mas consumo de ram pero menos tiempo de overhead, pq el hashmap se construye al principio de la aplicacion
        return getFile(carpeta, videoId, log);
    }


}
