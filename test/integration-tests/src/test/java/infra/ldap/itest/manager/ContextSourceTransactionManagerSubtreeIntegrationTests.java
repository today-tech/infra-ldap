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

package infra.ldap.itest.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import infra.beans.factory.annotation.Autowired;
import infra.beans.factory.annotation.Qualifier;
import infra.core.io.ClassPathResource;
import infra.core.io.Resource;
import infra.ldap.NameNotFoundException;
import infra.ldap.core.LdapTemplate;
import infra.ldap.itest.AbstractLdapTemplateIntegrationTests;
import infra.ldap.itest.transaction.compensating.manager.DummyDao;
import infra.ldap.itest.transaction.compensating.manager.DummyException;
import infra.test.context.ContextConfiguration;
import infra.transaction.support.TransactionSynchronizationManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Integration tests for
 * {@link infra.ldap.transaction.compensating.manager.ContextSourceAndDataSourceTransactionManager}
 * that tests unbind/rebind of recursive entries.
 *
 * @author Mattias Hellborg Arthursson
 */
@ContextConfiguration(locations = { "/conf/ldapTemplateTransactionSubtreeTestContext.xml" })
public class ContextSourceTransactionManagerSubtreeIntegrationTests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	@Qualifier("dummyDao")
	private DummyDao dummyDao;

	@Autowired
	private LdapTemplate ldapTemplate;

	@BeforeEach
	public void prepareTestedInstance() throws Exception {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	protected Resource getLdifFileResource() {
		return new ClassPathResource("/setup_data_subtree.ldif");
	}

	@Test
	public void testLdap168DeleteRecursively() {
		this.dummyDao.deleteRecursively("ou=company1,ou=Sweden");

		try {
			this.ldapTemplate.lookup("ou=company1,ou=Sweden");
			fail("NameNotFoundException expected");
		}
		catch (NameNotFoundException expected) {
			assertThat(true).isTrue();
		}
	}

	@Test
	public void testLdap168DeleteWithException() {
		try {
			this.dummyDao.deleteRecursivelyWithException("ou=company1,ou=Sweden");
			fail("DummyException expected");
		}
		catch (DummyException expected) {
			assertThat(true).isTrue();
		}

		// Entry should have been restored
		this.ldapTemplate.lookup("ou=company1,ou=Sweden");
	}

	@Test
	public void testLdap244CreateRecursively() {
		this.dummyDao.createRecursivelyAndUnbindSubnode();
	}

	@Test
	public void testLdap244CreateRecursivelyWithException() {
		try {
			this.dummyDao.createRecursivelyAndUnbindSubnodeWithException();
			fail("DummyException expected");
		}
		catch (DummyException expected) {
			assertThat(true).isTrue();
		}
	}

}
