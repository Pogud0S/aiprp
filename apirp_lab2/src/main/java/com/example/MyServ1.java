package com.example;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import com.example.util.DatabaseConnection;

@WebServlet(name = "MyServ1", urlPatterns = {"/MyServ1"})
public class MyServ1 extends HttpServlet {
    private DatabaseConnection dbConnection;

    @Override
    public void init() throws ServletException {
        dbConnection = new DatabaseConnection();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Устанавливаем кодировку
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        // Получаем параметры из запроса
        String word = request.getParameter("word");
        String lang0 = request.getParameter("lang0");
        String lang1 = request.getParameter("lang1");
        
        // Формируем JSON ответ
        StringBuilder jsonResponse = new StringBuilder();
        
        if (word != null && !word.trim().isEmpty() && lang0 != null && lang1 != null) {
            String translation = dbConnection.translateWord(word.trim(), lang0, lang1);
            
            jsonResponse.append("{");
            jsonResponse.append("\"word\":\"").append(escapeJson(word)).append("\",");
            jsonResponse.append("\"lang0\":\"").append(lang0).append("\",");
            jsonResponse.append("\"lang1\":\"").append(lang1).append("\",");
            jsonResponse.append("\"translation\":\"");
            
            if (translation != null) {
                jsonResponse.append(escapeJson(translation));
            } else {
                jsonResponse.append("Перевод не найден");
            }
            jsonResponse.append("\"");
            jsonResponse.append("}");
        } else {
            jsonResponse.append("{");
            jsonResponse.append("\"error\":\"Неверные параметры запроса\"");
            jsonResponse.append("}");
        }
        
        System.out.println("Sending JSON: " + jsonResponse.toString()); // для отладки
        out.print(jsonResponse.toString());
        out.flush();
    }
    
    // Вспомогательный метод для экранирования JSON
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t")
                  .replace("/", "\\/");
    }
}