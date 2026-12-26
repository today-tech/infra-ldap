/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

// Modifications Copyright 2026 - present the TODAY authors.

package infra.gradle.convention;

import org.gradle.api.Project;
import org.gradle.api.artifacts.repositories.MavenArtifactRepository;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class RepositoryConventionPluginTests {

	@ParameterizedTest
	@ValueSource(strings = { "1.0-SNAPSHOT", "1.0-M1", "1.0" })
	void resolvesInfraSnapshotsRegardlessOfProjectVersion(String version) {
		Project project = ProjectBuilder.builder().build();
		project.setVersion(version);
		project.getPluginManager().apply("infra.convention.repository");
		assertThat(project.getRepositories().withType(MavenArtifactRepository.class))
				.extracting(repository -> repository.getUrl().toString())
				.hasSize(3)
				.endsWith("https://repo.maven.apache.org/maven2/", "https://central.sonatype.com/repository/maven-snapshots/");
	}

}
