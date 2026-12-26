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

package infra.gradle.convention

import io.spring.nohttp.gradle.NoHttpPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.plugins.PluginManager

class RootProjectPlugin implements Plugin<Project> {

	@Override
	void apply(Project project) {
		PluginManager pluginManager = project.getPluginManager()
		pluginManager.apply(BasePlugin)
		pluginManager.apply(RepositoryConventionPlugin)
		pluginManager.apply(NoHttpPlugin)
		pluginManager.apply("org.sonarqube")

		String projectName = Utils.getProjectName(project)
		String repositoryUrl = "https://github.com/today-tech/${projectName}"
		project.sonarqube {
			properties {
				property "sonar.java.coveragePlugin", "jacoco"
				property "sonar.projectName", projectName
				property "sonar.jacoco.reportPath", "${project.layout.buildDirectory.get().asFile.name}/jacoco.exec"
				property "sonar.links.homepage", repositoryUrl
				property "sonar.links.ci", "${repositoryUrl}/actions"
				property "sonar.links.issue", "${repositoryUrl}/issues"
				property "sonar.links.scm", repositoryUrl
				property "sonar.links.scm_dev", "${repositoryUrl}.git"
			}
		}

	}

}
