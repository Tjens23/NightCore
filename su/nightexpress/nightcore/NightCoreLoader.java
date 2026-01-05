package su.nightexpress.nightcore;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository.Builder;

public class NightCoreLoader implements PluginLoader {
   public void classloader(PluginClasspathBuilder classpathBuilder) {
      MavenLibraryResolver resolver = new MavenLibraryResolver();
      resolver.addRepository((new Builder("maven", "default", "https://repo1.maven.org/maven2/")).build());
      resolver.addDependency(new Dependency(new DefaultArtifact("com.zaxxer:HikariCP:6.0.0"), (String)null));
      resolver.addDependency(new Dependency(new DefaultArtifact("it.unimi.dsi:fastutil-core:8.5.13"), (String)null));
      classpathBuilder.addLibrary(resolver);
   }
}
