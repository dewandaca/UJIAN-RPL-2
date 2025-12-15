package ujian;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ujian.config.AppConfig;
import ujian.service.TaskService;
import ujian.ui.MainFrame;

import javax.swing.*;

/**
 * Main Application Class
 * Entry point untuk aplikasi Matriks Eisenhower
 * Mengintegrasikan Spring Framework dengan Java Swing
 */
public class Main {
    
    public static void main(String[] args) {
        // Set Look and Feel - gunakan Nimbus untuk mendukung custom colors
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            
            // Anti-aliasing untuk text
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Run Swing di EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            try {
                // Inisialisasi Spring Application Context
                AnnotationConfigApplicationContext context = 
                    new AnnotationConfigApplicationContext(AppConfig.class);
                
                // Tambahkan shutdown hook untuk menutup context saat aplikasi ditutup
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    System.out.println("Menutup aplikasi...");
                    context.close();
                }));

                // Dapatkan TaskService dari Spring Context
                TaskService taskService = context.getBean(TaskService.class);

                // Buat dan tampilkan MainFrame
                MainFrame mainFrame = new MainFrame(taskService);
                mainFrame.setVisible(true);
                
                System.out.println("===========================================");
                System.out.println("  APLIKASI MATRIKS EISENHOWER");
                System.out.println("  Task Manager berhasil dijalankan!");
                System.out.println("===========================================");
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Gagal menjalankan aplikasi!\n\n" +
                    "Pastikan:\n" +
                    "1. XAMPP MySQL sudah running\n" +
                    "2. Database 'eisenhower_db' sudah dibuat\n\n" +
                    "Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
