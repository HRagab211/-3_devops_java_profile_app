package com.devops.profile.web;

import com.devops.profile.config.AppConfig;
import com.devops.profile.model.CacheResult;
import com.devops.profile.model.DashboardModel;
import com.devops.profile.model.DatabaseResult;
import com.devops.profile.model.MessagingResult;
import com.devops.profile.service.CacheService;
import com.devops.profile.service.DatabaseService;
import com.devops.profile.service.MessagingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        AppConfig config = AppConfig.load();
        DatabaseResult database = DatabaseService.loadProfile(config);
        CacheResult cache = CacheService.check(config);
        MessagingResult messaging = MessagingService.check(config);
        DashboardModel dashboard = new DashboardModel(config, database, cache, messaging, getServletContext().getServerInfo());

        request.setAttribute("dashboard", dashboard);
        request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
    }
}
