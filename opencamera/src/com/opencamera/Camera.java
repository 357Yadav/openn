package com.opencamera;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

public class Camera extends JFrame {
    private JLabel cameraScreen;
    private JButton btnCapture;
    private VideoCapture capture;
    private Mat image;
    private boolean clicked = false;

    public Camera() {
        setLayout(null);

        cameraScreen = new JLabel();
        cameraScreen.setBounds(0, 0, 640, 480);
        add(cameraScreen);

        btnCapture = new JButton("Capture");
        btnCapture.setBounds(270, 490, 100, 30);
        add(btnCapture);

        btnCapture.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clicked = true;
            }
        });

        setSize(new Dimension(640, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void startCamera() {
        capture = new VideoCapture(0);
        image = new Mat();

        if (!capture.isOpened()) {
            System.out.println("Error: Camera not detected!");
            return;
        }

        byte[] imageData;
        ImageIcon icon;

        while (true) {
            capture.read(image);

            if (!image.empty()) {
                // Convert matrix to byte
                MatOfByte buf = new MatOfByte();
                Imgcodecs.imencode(".jpg", image, buf);
                imageData = buf.toArray();

                // Show in JLabel
                icon = new ImageIcon(imageData);
                cameraScreen.setIcon(icon);
                cameraScreen.repaint();
            }

            // Capture and save image
            if (clicked) {
                String name = JOptionPane.showInputDialog(this, "Enter image name:");
                if (name == null || name.trim().isEmpty()) {
                    name = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss").format(new Date());
                }

                // Create folder if not exists
                java.io.File dir = new java.io.File("images");
                if (!dir.exists()) dir.mkdirs();

                Imgcodecs.imwrite("images/" + name + ".jpg", image);
                System.out.println("Image saved: images/" + name + ".jpg");
                clicked = false;
            }

            try {
                Thread.sleep(30); // delay for smooth frame rate
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        System.out.println("OpenCV library loaded successfully!");

        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                Camera camera = new Camera();

                // Start camera feed on a new thread
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        camera.startCamera();
                    }
                }).start();
            }
        });
    }
}
