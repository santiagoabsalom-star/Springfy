package com.surrogate.springfy.utils;

import com.surrogate.springfy.services.auth.AuthService;
import com.surrogate.springfy.services.auth.JWT.JWTService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class StartupListener {

    private final AuthService authService;

    //    private final DownloadService downloadService;
//    private final SearchService searchService;
 /*  private final AudioRepository audioRepository;
*/
    ZoneId uruguayZone = ZoneId.of("America/Montevideo");
    @EventListener(JWTService.class)
    void onJWTStartup(){

    }

    @EventListener(ApplicationReadyEvent.class)
    void onAppReady() throws Exception {


        authService.createSystemAdminIfNotExists();



//
//        List<Audio> audios = audioRepository.findAll();
//        File carpeta= new File(rutaMp3);
//        for (Audio audio : audios) {
//
//            String songId= audio.getAudioId();
//
//            File song= getFile(carpeta, songId,log );
//            if(song!=null) {
//                FileTime fileTime = Files.getLastModifiedTime(song.toPath());
//                LocalDateTime localDateTime= LocalDateTime.ofInstant(fileTime.toInstant(),uruguayZone );
//                log.info("Poniendo en song: {} el tiempo: {}",audio.getNombreaudio(),localDateTime);
//                audio.setFechaDescargado(localDateTime);
//
//                audioRepository.save(audio);
//            }
//        }











//        HashMap<String, Integer> duration = new HashMap<>();


//        File carpetaWavs = new File(rutaWav);
//        File carpetaMp3 = new File(rutaMp3);
//        Pattern pattern = Pattern.compile("\\[([a-zA-Z0-9_-]{11})]");
//        audioRepository.deleteAll();
//
//        for(File file : Objects.requireNonNull(carpetaWavs.listFiles())) {
//        Matcher matcher = pattern.matcher(file.getName());
//
//        if(matcher.find()) {
//
//            String videoId= matcher.group(1);
//            log.info("Video id: {}", videoId);
//            String rutaAudio = file.getAbsolutePath();
//            String nombre = file.getName();
//            Audio audio = new Audio();
//            audio.setPath(rutaAudio);
//            audio.setNombreaudio(nombre);
//            Integer duracion= (int)getDurationSeconds(file);
//            duration.put(videoId, duracion);
//            log.info("Duracion de esta maldita cancion es de {}", duracion);
//            audio.setDuration((int )getDurationSeconds(file));
//
//            audio.setAudioId(videoId);
//            audio.setTipo("wav");
//            log.info("Duracion en audio es {}", audio.getDuration());
//            audioRepository.save(audio);
//        }
//        }
//        for(File file : Objects.requireNonNull(carpetaMp3.listFiles())) {
//            Matcher matcher = pattern.matcher(file.getName());
//            if(matcher.find()) {
//            String videoId= matcher.group(1);
//                String rutaAudio = file.getAbsolutePath();
//                String nombre = file.getName();
//                Audio audio = new Audio();
//
//                audio.setPath(rutaAudio);
//                audio.setDuration(duration.get(videoId));
//                audio.setNombreaudio(nombre);
//                audio.setAudioId(videoId);
//                audio.setTipo("mp3");
//                audioRepository.save(audio);
//            }
//        }
    }
/*
    void CambiarPath(){
        List<Audio> audioList= audioRepository.findAll();
        File file= new File(rutaMp3);
        if(file.isDirectory()){
            for (Audio audio : audioList) {

            }
        }

    }
*/

}

