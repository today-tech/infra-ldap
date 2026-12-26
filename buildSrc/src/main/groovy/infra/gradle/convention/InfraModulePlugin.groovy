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


import org.gradle.api.Project
import org.gradle.api.plugins.JavaLibraryPlugin
import org.gradle.api.plugins.PluginManager
import org.gradle.api.tasks.bundling.Jar
import infra.gradle.maven.InfraMavenPlugin

/**
 * @author Rob Winch
 */
class InfraModulePlugin extends AbstractInfraJavaPlugin {

	@Override
	void additionalPlugins(Project project) {
		PluginManager pluginManager = project.getPluginManager();
		pluginManager.apply(JavaLibraryPlugin.class)
		pluginManager.apply(InfraMavenPlugin.class);
		pluginManager.apply("infra.convention.jacoco");

		project.tasks.withType(Jar) {
			from(project.rootProject.files('LICENSE.txt', 'notice.txt')) {
				into('META-INF')
			}
		}
	}

}
