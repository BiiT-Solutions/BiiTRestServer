package com.biit.server.controller;

import com.biit.server.logger.CacheControllerLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Controller;

@Controller
public class CacheController {

    @Autowired
    private CacheManager cacheManager;


    public void deleteAllCache() {
        cacheManager.getCacheNames().parallelStream().forEach(name -> {
            CacheControllerLogger.info(this.getClass(), "Clearing cache '{}'.", name);
            cacheManager.getCache(name).clear();
        });
    }
}
