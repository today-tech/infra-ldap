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

package infra.ldap.itest.control;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import infra.beans.factory.annotation.Autowired;
import infra.core.io.ClassPathResource;
import infra.test.context.ContextConfiguration;
import infra.test.context.junit.jupiter.InfraExtension;

import java.io.IOException;
import java.util.List;

import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.SearchControls;

import infra.ldap.control.PagedResultsControlExchangeDirContextProcessor;
import infra.ldap.core.AttributesMapper;
import infra.ldap.core.ContextSource;
import infra.ldap.core.LdapOperations;
import infra.ldap.core.support.LdapOperationsCallback;
import infra.ldap.core.support.SingleContextSource;
import infra.ldap.support.LdapUtils;
import infra.ldap.test.LdapTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Mattias Hellborg Arthursson
 */
@ExtendWith(InfraExtension.class)
@ContextConfiguration("classpath:/conf/pagedSearchTestContext.xml")
public class PagedSearchITests {

  @Autowired
  private ContextSource contextSource;

  private static final AttributesMapper<String> CN_ATTRIBUTES_MAPPER = new AttributesMapper<>() {
    @Override
    public String mapFromAttributes(Attributes attributes) throws NamingException {
      return attributes.get("cn").get().toString();
    }
  };

  @BeforeEach
  public void prepareTestedData() throws IOException, NamingException {
    LdapTestUtils.cleanAndSetup(this.contextSource, LdapUtils.newLdapName("ou=People"),
            new ClassPathResource("/setup_data.ldif"));
  }

  @AfterEach
  public void cleanup() throws NamingException {
    LdapTestUtils.clearSubContexts(this.contextSource, LdapUtils.newLdapName("ou=People"));
  }

  @Test
  public void testPaged() {
    final SearchControls searchControls = new SearchControls();
    searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);

    // There should be three pages of three entries, and one final page with one entry
    final PagedResultsControlExchangeDirContextProcessor processor = new PagedResultsControlExchangeDirContextProcessor(3);

    SingleContextSource.doWithSingleContext(this.contextSource, new LdapOperationsCallback<>() {
      @Override
      public Object doWithLdapOperations(LdapOperations operations) {
        List<String> result = operations.search("ou=People", "(&(objectclass=person))", searchControls,
                CN_ATTRIBUTES_MAPPER, processor);
        assertThat(result).hasSize(3);

        result = operations.search("ou=People", "(&(objectclass=person))", searchControls, CN_ATTRIBUTES_MAPPER,
                processor);
        assertThat(result).hasSize(3);

        result = operations.search("ou=People", "(&(objectclass=person))", searchControls, CN_ATTRIBUTES_MAPPER,
                processor);
        assertThat(result).hasSize(3);

        result = operations.search("ou=People", "(&(objectclass=person))", searchControls, CN_ATTRIBUTES_MAPPER,
                processor);
        assertThat(result).hasSize(1);

        assertThat(processor.hasMore()).isFalse();
        return null;
      }
    });

  }

}
