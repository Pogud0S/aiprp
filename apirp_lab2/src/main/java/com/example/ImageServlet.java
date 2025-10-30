import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;


@WebServlet("/image") // Пример URL, по которому будет доступен сервлет
public class ImageServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. Путь к изображению на сервере
        String filePath = "C:/java_projects/apirp_lab2/src/main/webapp/images/test1.jpg";
        File imageFile = new File(filePath);

        // 2. Настройка заголовков ответа
        response.setContentType("image/jpg"); // Укажите правильный MIME-тип
        response.setHeader("Content-Disposition", "attachment; filename=\"" + imageFile.getName() + "\"");

        // 3. Чтение файла и отправка данных клиенту
        try (OutputStream out = response.getOutputStream();
             FileInputStream in = new FileInputStream(imageFile)) {

            byte[] buffer = new byte[4096];
            int bytesRead = -1;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }
}