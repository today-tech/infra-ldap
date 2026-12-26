// Modifications Copyright 2026 - present the TODAY authors.

package infra.gradle.convention;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import infra.gradle.TestKit;

import static org.assertj.core.api.Assertions.assertThat;

class InfraMavenPluginITests {

	@Test
	void publishToLocalRepository(@TempDir Path project) throws Exception {
		new TestKit(project.toFile()).withProjectResource("samples/maven/install")
				.withArguments("publishAllPublicationsToLocalRepository").build();
		Path module = project.resolve("build/publications/repos/example/sample/1.0");
		assertThat(module.resolve("sample-1.0.jar")).isRegularFile();
		assertThat(module.resolve("sample-1.0-sources.jar")).isRegularFile();
		assertThat(module.resolve("sample-1.0-javadoc.jar")).isRegularFile();
		assertThat(module.resolve("sample-1.0.pom")).content().contains("<artifactId>sample</artifactId>");
	}

	@Test
	void signPublicationInMemory(@TempDir Path project) throws Exception {
		var environment = new HashMap<>(System.getenv());
		var key = Path.of(getClass().getResource("/test-private.pgp").toURI());
		environment.put("ORG_GRADLE_PROJECT_signingKey", Files.readString(key));
		environment.put("ORG_GRADLE_PROJECT_signingPassword", "password");
		new TestKit(project.toFile()).withProjectResource("samples/maven/signing")
				.withArguments("publishAllPublicationsToLocalRepository").withEnvironment(environment).build();
		Path module = project.resolve("build/publications/repos/example/signing/1.0");
		assertThat(module.resolve("signing-1.0.jar.asc")).isNotEmptyFile();
		assertThat(module.resolve("signing-1.0.pom.asc")).isNotEmptyFile();
	}

}
