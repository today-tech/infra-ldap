// Modifications Copyright 2026 - present the TODAY authors.

package infra.gradle.convention;

import java.io.File;
import java.nio.file.Path;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.TaskOutcome;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

public class JacocoPluginITests{
	private infra.gradle.TestKit testKit;

	@BeforeEach
	void setup(@TempDir Path tempDir) {
		this.testKit = new infra.gradle.TestKit(tempDir.toFile());
	}

	@Test
	public void checkWithJavaPlugin() throws Exception {
		BuildResult result = this.testKit.withProjectResource("samples/jacoco/java/")
				.withArguments("check")
				.build();
		assertThat(result.task(":check").getOutcome()).isEqualTo(TaskOutcome.SUCCESS);
		assertThat(new File(testKit.getRootDir(), "build/jacoco")).exists();
		assertThat(new File(testKit.getRootDir(), "build/reports/jacoco/test/html/")).exists();
	}
}
