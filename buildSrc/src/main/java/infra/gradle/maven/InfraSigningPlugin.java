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

package infra.gradle.maven;

import java.util.concurrent.Callable;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.plugins.signing.SigningExtension;
import org.gradle.plugins.signing.SigningPlugin;

public class InfraSigningPlugin implements Plugin<Project> {
	@Override
	public void apply(Project project) {
		project.getPluginManager().apply(SigningPlugin.class);
		SigningExtension signing = project.getExtensions().getByType(SigningExtension.class);
		signing.setRequired((Callable<Boolean>) () ->
				project.getGradle().getTaskGraph().hasTask(":uploadMavenCentralBundle"));
		if (project.hasProperty("signingKey")) {
			configureInMemoryKey(project, signing);
		}
		PublishingExtension publishing = project.getExtensions().getByType(PublishingExtension.class);
		signing.sign(publishing.getPublications());
	}

	private void configureInMemoryKey(Project project, SigningExtension signing) {
		String signingKeyId = (String) project.findProperty("signingKeyId");
		String signingKey = (String) project.findProperty("signingKey");
		String signingPassword = (String) project.findProperty("signingPassword");
		if (signingKeyId != null) {
			signing.useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword);
		} else {
			signing.useInMemoryPgpKeys(signingKey, signingPassword);
		}
	}
}
