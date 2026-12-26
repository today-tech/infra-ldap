/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Modifications Copyright 2026 - present the TODAY authors.

package infra.ldap.itest;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import javax.naming.Name;
import javax.naming.NamingException;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import infra.beans.factory.annotation.Autowired;
import infra.beans.factory.annotation.Qualifier;
import infra.beans.factory.annotation.Value;
import infra.core.io.ByteArrayResource;
import infra.core.io.ClassPathResource;
import infra.core.io.Resource;
import infra.ldap.core.ContextSource;
import infra.ldap.support.LdapUtils;
import infra.ldap.test.LdapTestUtils;
import infra.test.annotation.DirtiesContext;
import infra.test.context.TestExecutionListeners;
import infra.test.context.junit.jupiter.InfraExtension;
import infra.test.context.support.DependencyInjectionTestExecutionListener;
import infra.test.context.support.DirtiesContextTestExecutionListener;

@DirtiesContext
@ExtendWith(InfraExtension.class)
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class })
public abstract class AbstractLdapTemplateIntegrationTests {

	private static final String DEFAULT_BASE = "dc=261consulting,dc=com";

	@Autowired
	@Qualifier("contextSource")
	protected ContextSource contextSource;

	@Value("${base}")
	protected String base;

	@BeforeEach
	public void cleanAndSetup() throws NamingException, IOException {
		Resource ldifResource = getLdifFileResource();
		if (!LdapUtils.newLdapName(this.base).equals(LdapUtils.newLdapName(DEFAULT_BASE))) {
			List<String> lines = IOUtils.readLines(ldifResource.getInputStream());

			StringWriter sw = new StringWriter();
			PrintWriter writer = new PrintWriter(sw);
			for (String line : lines) {
				writer.println(StringUtils.replace(line, DEFAULT_BASE, this.base));
			}

			writer.flush();
			ldifResource = new ByteArrayResource(sw.toString().getBytes("UTF8"));
		}

		LdapTestUtils.cleanAndSetup(this.contextSource, getRoot(), ldifResource);
	}

	protected Resource getLdifFileResource() {
		return new ClassPathResource("/setup_data.ldif");
	}

	protected Name getRoot() {
		return LdapUtils.emptyLdapName();
	}

}
