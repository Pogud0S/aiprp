package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main extends JFrame {


        public Main() {
            setTitle("Простой видео плеер");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new FlowLayout());

            JButton playButton = new JButton("Запустить видео с сервера");
            playButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    playVideoFromServer();
                }
            });

            add(playButton);
            pack();
            setSize(300, 100);
            setLocationRelativeTo(null);
        }

        private void playVideoFromServer() {
            String serverUrl = "http://localhost:8080/apirp_lab2/video";

            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try {
                        // Создаем временный файл
                        Path tempFile = Files.createTempFile("video", ".mp4");

                        // Скачиваем видео (упрощенная версия)
                        downloadVideo(serverUrl, tempFile);

                        // Запускаем в системном плеере
                        openWithSystemPlayer(tempFile);

                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(Main.this,
                                "Ошибка: " + ex.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    return null;
                }
            };

            worker.execute();
        }

        private void downloadVideo(String url, Path outputPath) throws IOException {

            try {
                Process process;

                    process = new ProcessBuilder("curl", "-o", outputPath.toString(), url)
                            .start();

                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    throw new IOException("Failed to download video, exit code: " + exitCode);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Download interrupted", e);
            }
        }

        private void openWithSystemPlayer(Path videoFile) throws IOException {
            String os = System.getProperty("os.name").toLowerCase();

            Process process;
            if (os.contains("win")) {
                // Windows - используем стандартный медиаплеер
                process = new ProcessBuilder("cmd", "/c", "start", "", videoFile.toString())
                        .start();
            } else if (os.contains("mac")) {
                // Mac OS
                process = new ProcessBuilder("open", videoFile.toString())
                        .start();
            } else {
                // Linux
                process = new ProcessBuilder("xdg-open", videoFile.toString())
                        .start();
            }

            // Не ждем завершения, чтобы пользователь мог просматривать видео
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new Main().setVisible(true);
                }
            });
        }
    }