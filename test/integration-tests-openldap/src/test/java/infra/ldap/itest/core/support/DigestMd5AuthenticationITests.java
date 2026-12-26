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

package infra.ldap.itest.core.support;

import javax.naming.directory.DirContext;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import infra.beans.factory.annotation.Autowired;
import infra.beans.factory.annotation.Qualifier;
import infra.core.io.ClassPathResource;
import infra.ldap.core.ContextSource;
import infra.ldap.core.LdapTemplate;
import infra.ldap.support.LdapUtils;
import infra.ldap.test.LdapTestUtils;
import infra.test.context.ContextConfiguration;
import infra.test.context.junit.jupiter.InfraExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify DIGEST-MD5 authentication support.
 *
 * @author Marvin S. Addison
 */
@ExtendWith(InfraExtension.class)
@ContextConfiguration(locations = { "/conf/ldapTemplateDigestMd5TestContext.xml" })
public class DigestMd5AuthenticationITests {

	@Autowired
	private LdapTemplate ldapTemplate;

	@Autowired
	@Qualifier("populateContextSource")
	private ContextSource contextSource;

	@BeforeEach
	public void prepareTestedInstance() throws Exception {
		LdapTestUtils.cleanAndSetup(this.contextSource, LdapUtils.newLdapName("ou=People"),
				new ClassPathResource("/setup_data.ldif"));
	}

	@AfterEach
	public void cleanup() throws Exception {
		LdapTestUtils.clearSubContexts(this.contextSource, LdapUtils.newLdapName("ou=People"));
	}

	@Test
	public void testAuthenticate() {
		DirContext ctxt = this.ldapTemplate.getContextSource().getContext("some.person1", "password");
		assertThat(ctxt).isNotNull();
	}

}
