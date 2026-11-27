package kaboygarage.tools;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.KaboyGarageApplication;
import kaboygarage.gui.LoginFrame;
import kaboygarage.gui.MainFrame;
import kaboygarage.model.Admin;
import kaboygarage.service.AuthService;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Uji inisialisasi seluruh frame/panel Swing dengan bean Spring.
 * Jalankan dengan:
 * mvn exec:java -Dexec.mainClass=kaboygarage.tools.GuiSmokeTest
 */
public final class GuiSmokeTest {

    private GuiSmokeTest() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] Environment headless, GUI smoke test tidak dijalankan.");
            return;
        }

        ConfigurableApplicationContext context = new SpringApplicationBuilder(KaboyGarageApplication.class)
                .web(WebApplicationType.NONE)
                .headless(false)
                .run(args);
        ApplicationContextHolder.setApplicationContext(context);

        AtomicReference<Throwable> error = new AtomicReference<>();
        try {
            Admin admin = context.getBean(AuthService.class).login("admin", "admin123");
            if (admin == null) {
                throw new IllegalStateException("Login admin gagal. Pastikan database sudah di-seed.");
            }

            SwingUtilities.invokeAndWait(() -> {
                try {
                    LoginFrame login = new LoginFrame(context);
                    login.dispose();

                    MainFrame main = new MainFrame(admin);
                    main.dispose();
                } catch (Throwable ex) {
                    error.set(ex);
                }
            });

            if (error.get() != null) {
                throw new IllegalStateException("GUI gagal diinisialisasi", error.get());
            }
            System.out.println("SEMUA GUI SMOKE TEST LULUS.");
        } catch (Throwable ex) {
            System.out.println("GUI SMOKE TEST GAGAL: " + ex.getMessage());
            ex.printStackTrace(System.out);
            System.exit(1);
        } finally {
            context.close();
        }
    }
}
