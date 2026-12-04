package cz.upce.fei.ems.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Serves the externally generated Android JavaDoc from its own directory.
 */
@Configuration
public class AndroidJavadocConfig implements WebMvcConfigurer {

    private final String location;

    public AndroidJavadocConfig(@Value("${docs.android.directory:./dist/android-javadoc}") String directory) {
        String uri = Path.of(directory).toAbsolutePath().normalize().toUri().toString();
        this.location = uri.endsWith("/") ? uri : uri + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // The build service may publish the documentation after backend startup.
        registry.addResourceHandler("/android-javadoc/**")
                .addResourceLocations(location);
    }
}
