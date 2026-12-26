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

import javax.naming.NamingException;

import org.junit.jupiter.api.Test;

import infra.beans.factory.annotation.Autowired;
import infra.dao.EmptyResultDataAccessException;
import infra.dao.IncorrectResultSizeDataAccessException;
import infra.ldap.AuthenticationException;
import infra.ldap.core.AuthenticatedLdapEntryContextCallback;
import infra.ldap.core.DirContextAdapter;
import infra.ldap.core.DirContextOperations;
import infra.ldap.core.LdapClient;
import infra.ldap.core.support.LookupAttemptingCallback;
import infra.ldap.filter.AndFilter;
import infra.ldap.filter.EqualsFilter;
import infra.ldap.query.LdapQuery;
import infra.ldap.query.LdapQueryBuilder;
import infra.ldap.support.LdapUtils;
import infra.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests for {@link LdapClient}'s authenticate methods.
 *
 * @author Josh Cummings
 */
@ContextConfiguration(locations = { "/conf/ldapClientTestContext.xml" })
public class DefaultLdapClientAuthenticationITests extends AbstractLdapTemplateIntegrationTests {

	@Autowired
	private LdapClient tested;

	@Test
	@NoAdTests
	public void testAuthenticate() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().base(LdapUtils.emptyLdapName()).filter(filter);
		this.tested.authenticate().query(query).password("password").execute();
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQuery() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		this.tested.authenticate().query(query).password("password").execute();
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithInvalidPassword() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndInvalidPassword() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLookupOperationPerformedOnAuthenticatedContext() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		AuthenticatedLdapEntryContextCallback contextCallback = (ctx, entry) -> {
			try {
				DirContextAdapter adapter = (DirContextAdapter) ctx.lookup(entry.getRelativeDn());
				assertThat(adapter.getStringAttribute("cn")).isEqualTo("Some Person3");
			}
			catch (NamingException ex) {
				throw new RuntimeException("Failed to lookup " + entry.getRelativeDn(), ex);
			}
		};
		this.tested.authenticate().query(query).password("password").execute((ctx, entry) -> {
			contextCallback.executeWithContext(ctx, entry);
			return null;
		});
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndMapper() {
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		DirContextOperations ctx = this.tested.authenticate()
			.query(query)
			.password("password")
			.execute(new LookupAttemptingCallback());

		assertThat(ctx).isNotNull();
		assertThat(ctx.getStringAttribute("uid")).isEqualTo("some.person3");
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithLdapQueryAndMapperAndInvalidPassword() {
		LdapQuery query = LdapQueryBuilder.query().where("objectclass").is("person").and("uid").is("some.person3");
		assertThatExceptionOfType(AuthenticationException.class).isThrownBy(() -> this.tested.authenticate()
			.query(query)
			.password("invalidpassword")
			.execute(new LookupAttemptingCallback()));
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithInvalidPasswordAndCollectedException() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(AuthenticationException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("invalidpassword").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithFilterThatDoesNotMatchAnything() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person"))
			.and(new EqualsFilter("uid", "some.person.that.isnt.there"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(EmptyResultDataAccessException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("password").execute());
	}

	@Test
	@NoAdTests
	public void testAuthenticateWithFilterThatMatchesSeveralEntries() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("cn", "Some Person"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		assertThatExceptionOfType(IncorrectResultSizeDataAccessException.class)
			.isThrownBy(() -> this.tested.authenticate().query(query).password("password").execute());
	}

	@Test
	@NoAdTests
	public void testLookupAttemptingCallback() {
		AndFilter filter = new AndFilter();
		filter.and(new EqualsFilter("objectclass", "person")).and(new EqualsFilter("uid", "some.person3"));
		LdapQuery query = LdapQueryBuilder.query().filter(filter);
		LookupAttemptingCallback callback = new LookupAttemptingCallback();
		this.tested.authenticate().query(query).password("password").execute(callback);
	}

}
