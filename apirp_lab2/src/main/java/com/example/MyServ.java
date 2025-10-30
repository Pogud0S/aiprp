package com.example;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import com.example.util.DatabaseConnection;


public class MyServ extends HttpServlet {
    private DatabaseConnection dbConnection;

    @Override
    public void init() throws ServletException {
        dbConnection = new DatabaseConnection();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        
        // Получаем параметры из формы
        String word = request.getParameter("txt");
        String lang0 = request.getParameter("lang0");
        String lang1 = request.getParameter("lang1");
        
        String translation = "";
        
        // Если слово введено - ищем перевод
        if (word != null && !word.trim().isEmpty() && lang0 != null && lang1 != null) {
            String result = dbConnection.translateWord(word.trim(), lang0, lang1);
            translation = (result != null) ? result : "Перевод не найден";
        }
        
        // Перенаправляем обратно на index.html с параметром перевода
        response.sendRedirect("index.html?translation=" + 
            java.net.URLEncoder.encode(translation, "UTF-8") +
            "&word=" + (word != null ? java.net.URLEncoder.encode(word, "UTF-8") : "") +
            "&lang0=" + (lang0 != null ? lang0 : "") +
            "&lang1=" + (lang1 != null ? lang1 : ""));
    }
}