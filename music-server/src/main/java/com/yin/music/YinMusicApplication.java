package com.yin.music;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.yin.music.config.AiMusicProperties;
import com.yin.music.config.MediaProperties;

@SpringBootApplication
@MapperScan("com.yin.music.mapper")
@EnableScheduling
@EnableConfigurationProperties({ MediaProperties.class, AiMusicProperties.class })
public class YinMusicApplication {

    public static void main(String[] args) {
        SpringApplication.run(YinMusicApplication.class, args);
    }

}

