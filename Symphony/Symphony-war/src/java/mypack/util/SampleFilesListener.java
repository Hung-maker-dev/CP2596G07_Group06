//-------------------------- MAIN ----------------------------//
//  Filename	:	SampleFilesListener.java
//  Purpose		:	Copies the files of the sample data to the upload folder when the website starts.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** UC14.2, UC14.4, UC30.2 The sample data of symphony_db.sql points to these files; a file that already exists is kept. */
@WebListener
public class SampleFilesListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(SampleFilesListener.class.getName());
    private static final String FOLDER = "/WEB-INF/sample-files/";

    @Override public void contextInitialized(ServletContextEvent event) {
        Set<String> paths = event.getServletContext().getResourcePaths(FOLDER);
        if (paths == null) return;
        for (String path : paths) {
            try (InputStream in = event.getServletContext().getResourceAsStream(path)) {
                Path target = FileStore.dir().resolve(path.substring(FOLDER.length()));
                if (in != null && Files.notExists(target)) Files.copy(in, target);
            } catch (IOException e) { LOGGER.log(Level.WARNING, "Sample file not copied: " + path, e); }
        }
    }
}
