// Modifications Copyright 2026 - present the TODAY authors.

package infra.gradle.convention;

import java.nio.file.Path;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import infra.gradle.TestKit;

import static org.assertj.core.api.Assertions.assertThat;

class ShowcaseITests {

	@Test
	void buildAndGenerateMetadata(@TempDir Path project) throws Exception {
		BuildResult result = new TestKit(project.toFile()).withProjectResource("samples/showcase/")
				.withArguments("build", "generatePomFileForMavenJavaPublication", "--stacktrace")
				.build();
		assertThat(result.task(":sgbcs-core:build").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(project.resolve("sgbcs-core/build/publications/mavenJava/pom-default.xml"))
				.content().contains("<artifactId>sgbcs-core</artifactId>", "<name>TODAY Tech</name>",
						"<url>https://github.com/today-tech/infra-ldap</url>");
		assertThat(project.resolve("bom/build/publications/mavenJava/pom-default.xml"))
				.content().contains("<packaging>pom</packaging>");
	}

}
