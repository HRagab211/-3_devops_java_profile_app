package com.devops.profile.web;

import com.devops.profile.service.CacheService;
import com.devops.profile.service.DatabaseService;
import com.devops.profile.service.MessagingService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppLifecycleListener implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        MessagingService.shutdown();
        CacheService.shutdown();
        DatabaseService.shutdown();
    }
}
