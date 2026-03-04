package com.Sharayu.Controller;

//public class StampController {
//
//}
//package com.example.stamp.controller;
//
//import com.example.stamp.model.StampRequest;
//import com.example.stamp.service.StampService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import com.Sharayu.Model.StampRequest;
import com.Sharayu.Service.StampService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


@RestController
@RequestMapping("/api/stamp")
public class StampController {

    private final StampService stampService;

    public StampController(StampService stampService) {
        this.stampService = stampService;
     // Create scheduler with single thread
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        // Create the task (Cron Job)
        Runnable task = () -> {
            System.out.println("Cron Job executed at: " + LocalDateTime.now());
        };

        // Initial delay = 5 seconds
        // Run every = 10 seconds
        scheduler.scheduleAtFixedRate(task, 5, 10, TimeUnit.SECONDS);
        
    }
    
// // 🔹 This runs automatically every 10 seconds (after 5 sec delay)
//    @Scheduled(initialDelay = 5000, fixedRate = 10000)
//    public @ResponseBody byte[] runJob() throws IOException {
//        System.out.println("Scheduled Job Running...");
//
//        BufferedImage img = stampService.generateApprovedStamp(
//                "Approved",
//                "Green",
//                500
//        );
////        ByteArrayOutputStream out = new ByteArrayOutputStream();
////        ImageIO.write(img, "png", out);
////        return out.toByteArray();
//        // TODO: Save to file / DB / S3 etc.
//    }
    
//    @Scheduled(initialDelay = 5000, fixedRate = 10000)
//    public void runJob() throws IOException {
//
//        BufferedImage imgBytes = stampService.generateApprovedStamp("Approved","Green",500);
//        File file = new File("C:/Stamps/approved.png");
//        file.getParentFile().mkdirs();   // ensure folder exists
//
//        ImageIO.write(imgBytes, "png", file);
////        // 📁 Folder where the file will be saved
////        String folder = "D:/Stamps";
////
////        // 🕒 Unique filename (optional — prevents overwrite)
////        String fileName = "approved_" + System.currentTimeMillis() + ".png";
////
////        Path path = Path.of(folder, fileName);
////
////        // ✔ Ensure folder exists
////        Files.createDirectories(Path.of(folder));
////
////        // 💾 Save file
////        Files.write(path, imgBytes, StandardOpenOption.CREATE);
////
////        System.out.println("Saved: " + path);
//    }
    
    
    
    @GetMapping("/Run")
    @Scheduled(initialDelay = 5000, fixedRate = 10000)
    public void runJob() throws IOException {

        BufferedImage img = stampService.generateApprovedStamp(
                "Approved",
                "Green",
                500
        );
System.out.println("RUN ...");
        File file = new File("D:/Stamps/approved_" + System.currentTimeMillis() + ".png");
        file.getParentFile().mkdirs();

        ImageIO.write(img, "png", file);

        System.out.println("Saved: " + file.getAbsolutePath());
    }

    @PostMapping(
            value = "/create",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] createStampPost(@RequestBody StampRequest req) throws Exception {

        BufferedImage img = stampService.generateStamp(req);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }


//    @GetMapping(produces = MediaType.IMAGE_PNG_VALUE)
//    public @ResponseBody byte[] createStamp(
//            @RequestParam String text,
//            @RequestParam(defaultValue = "circle") String shape,
//            @RequestParam(defaultValue = "black") String color,
//            @RequestParam(defaultValue = "400") int size
//    ) throws Exception {
//
//        StampRequest req = new StampRequest();
//        req.setText(text);
//        req.setShape(shape);
//        req.setColor(color);
//        req.setSize(size);
//
//        BufferedImage img = stampService.generateStamp(req);
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        ImageIO.write(img, "png", out);
//        return out.toByteArray();
//    }
//    @GetMapping(
//            value = "/ring",
//            produces = MediaType.IMAGE_PNG_VALUE
//    )
//    public @ResponseBody byte[] createRingStamp(
//            @RequestParam(defaultValue = "U.S. POSTAGE") String top,
//            @RequestParam(defaultValue = "LONDON W3 6EH 9807") String bottom,
//            @RequestParam(defaultValue = "APR 124") String center,
//            @RequestParam(defaultValue = "circle") String shape,
//            @RequestParam(defaultValue = "black") String color,
//            @RequestParam(defaultValue = "600") int size
//    ) throws Exception {
//
//        BufferedImage img = stampService.generateRingStamp(
//                top,
//                bottom,
//                center,
//                shape,
//                color,
//                size
//        );
//
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        ImageIO.write(img, "png", out);
//        return out.toByteArray();
//    }

    
    @GetMapping(
            value = "/ring",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> createRingStamp(
            @RequestParam(defaultValue = "U.S. POSTAGE") String top,
            @RequestParam(defaultValue = "LONDON W3 6EH 9807") String bottom,
            @RequestParam(defaultValue = "APR 124") String center,
            @RequestParam(defaultValue = "circle") String shape,
            @RequestParam(defaultValue = "black") String color,
            @RequestParam(defaultValue = "600") int size
    ) throws Exception {

        BufferedImage img = stampService.generateRingStamp(
                top,
                bottom,
                center,
                shape,
                color,
                size
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);

        return ResponseEntity
                .ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(out.toByteArray());
    }

    
    @GetMapping(
            value = "/cancelled",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] createCancelledStamp(
            @RequestParam(defaultValue = "CANCELLED") String text,
            @RequestParam(defaultValue = "red") String color,
            @RequestParam(defaultValue = "600") int size
    ) throws Exception {

        BufferedImage img = stampService.generateCancelledStamp(
                text,
                color,
                size
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    
    @GetMapping(
            value = "/approved",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public @ResponseBody byte[] approvedStamp(
            @RequestParam(defaultValue = "APPROVED") String text,
            @RequestParam(defaultValue = "green") String color,
            @RequestParam(defaultValue = "700") int size
    ) throws Exception {

        BufferedImage img = stampService.generateApprovedStamp(text, color, size);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

}
