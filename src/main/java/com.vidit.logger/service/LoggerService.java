package com.vidit.logger.service;

import com.vidit.logger.config.LoggerConfig;
import org.springframework.stereotype.Service;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class LoggerService {

    public static LoggerService instance;
    private static LoggerConfig config;
    private final Path logFilePath;
    private final Object lock = new Object();


    private LoggerService(LoggerConfig config){
        LoggerService.config = config;
        this.logFilePath = Paths.get(config.getFilePath());
        try {
            Files.createDirectory(logFilePath.getParent());
        } catch(IOException io){
            throw new RuntimeException("Failed to create directory while creating Logger instance ", io);
        }
    }


    private static LoggerService getLoggerInstance(){
        if(instance == null){
            synchronized (LoggerService.class){
                if(instance == null){
                    instance = new LoggerService(config);
                }
            }

        }

        return instance;
    }


    private void log(String level, String message){
        if(!shouldLogLevel(level)) return;

        String formatted = String.format(
                "[%s] [%s] %s%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                level,
                message
        );

        synchronized(lock){
            System.out.println(formatted);
            try{
                rotateIfNeeded();
                Files.writeString(logFilePath, formatted, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e){
                e.printStackTrace();
                throw new RuntimeException("Error while trying to rotate file", e);
            }
        }
    }

    private void rotateIfNeeded(){
        if(Files.exists(logFilePath)){
            try {
                long size = Files.size(logFilePath);
                if(size > config.getMaxFileSizeBytes()){
                    String rotatedName = logFilePath.getFileName().toString().replace(".log",
                            "_" + System.currentTimeMillis() + ".log");
                    Files.move(logFilePath, logFilePath.resolveSibling(rotatedName));
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to find fileSize due to", e);
            }
        }
    }

    private boolean shouldLogLevel(String currentlevel){
        int desiredRank = levelRank(currentlevel);
        int currentRank = levelRank(config.getLevel());
        return currentRank >= desiredRank;
    }

    private int levelRank(String level){
        return switch(level){
            case "ERROR" -> 3;
            case "DEBUG" -> 2;
            case "INFO" -> 1;
            default -> 0;
        };
    }
}