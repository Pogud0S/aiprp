package com.example;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet(urlPatterns = {"/video"})
public class VideoServlet extends HttpServlet {

    
    private static final long serialVersionUID = 1L;
    private static final int BUFFER_SIZE = 8192; // 8KB buffer
    
    // Путь к папке с видео файлами
    private String videoDirectory;

    @Override
    public void init() throws ServletException {
        // Получаем путь к папке с видео из параметров контекста
        videoDirectory = getServletContext().getInitParameter("videoStoragePath");
        System.out.println(videoDirectory);
        if (videoDirectory == null) {
            videoDirectory = "C:/java_projects/apirp_lab2/src/main/webapp" + "/videos/sample.mp4";
        }
        System.out.println(videoDirectory);
       
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
      
        String videoPath= "C:/java_projects/apirp_lab2/src/main/webapp/videos/sample.mp4";  
        Path path = Paths.get(videoPath);
        
        File videoFile;
        videoFile = path.toFile();
        
        // Проверяем существование файла
        if (!videoFile.exists() || !videoFile.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Video file not found");
            return;
        }

        // Поддерживаемые видео форматы
        String mimeType = getServletContext().getMimeType(videoPath);
        if (mimeType == null) {
            mimeType = "video/mp4"; // По умолчанию
        }

        // Поддержка потоковой передачи (range requests)
        String rangeHeader = request.getHeader("Range");
        if (rangeHeader != null) {
            handleRangeRequest(videoFile, rangeHeader, response, mimeType);
        } else {
            handleFullRequest(videoFile, response, mimeType);
        }
    }

    private void handleFullRequest(File videoFile, HttpServletResponse response, 
                                  String mimeType) throws IOException {
        
        response.setContentType(mimeType);
        response.setHeader("Content-Length", String.valueOf(videoFile.length()));
        response.setHeader("Accept-Ranges", "bytes");
        
        try (InputStream inputStream = new FileInputStream(videoFile);
             OutputStream outputStream = response.getOutputStream()) {
            
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }

    private void handleRangeRequest(File videoFile, String rangeHeader, 
                                   HttpServletResponse response, String mimeType) throws IOException {
        
        long fileLength = videoFile.length();
        String range = rangeHeader.replace("bytes=", "");
        String[] ranges = range.split("-");
        
        long start = Long.parseLong(ranges[0]);
        long end = ranges.length > 1 ? Long.parseLong(ranges[1]) : fileLength - 1;
        
        if (end >= fileLength) {
            end = fileLength - 1;
        }

        long contentLength = end - start + 1;

        response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
        response.setContentType(mimeType);
        response.setHeader("Content-Length", String.valueOf(contentLength));
        response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
        response.setHeader("Accept-Ranges", "bytes");

        try (RandomAccessFile randomAccessFile = new RandomAccessFile(videoFile, "r");
             OutputStream outputStream = response.getOutputStream()) {
            
            randomAccessFile.seek(start);
            
            byte[] buffer = new byte[BUFFER_SIZE];
            long bytesToRead = contentLength;
            int bytesRead;
            
            while (bytesToRead > 0 && 
                   (bytesRead = randomAccessFile.read(buffer, 0, 
                           (int) Math.min(buffer.length, bytesToRead))) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                bytesToRead -= bytesRead;
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
    }
}