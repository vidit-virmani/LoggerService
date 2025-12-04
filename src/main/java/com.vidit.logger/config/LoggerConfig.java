package com.vidit.logger.config;


import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "logger")
public class LoggerConfig{
    public String level;
    public String filePath;
    private long maxFileSizeBytes;


    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getMaxFileSizeBytes() {
        return maxFileSizeBytes;
    }

    public void setMaxFileSizeBytes(long maxFileSizeBytes) {
        this.maxFileSizeBytes = maxFileSizeBytes;
    }


    public String getLevel(){
        return level;
    }

    public void setLevel(String level){
        this.level = level;
    }

}