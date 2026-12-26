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

import org.junit.jupiter.api.Test;
import infra.context.support.ClassPathXmlApplicationContext;

import javax.naming.ldap.LdapName;

import infra.ldap.core.support.BaseLdapPathBeanPostProcessor;
import infra.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for
 * {@link BaseLdapPathBeanPostProcessor}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BaseLdapPathBeanPostprocessorNamespaceConfigITests {

  @Test
  public void testPostProcessBeforeInitializationWithNamespaceConfig() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorNamespaceTestContext.xml");
    DummyBaseLdapPathAware tested = ctx.getBean(DummyBaseLdapPathAware.class);

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("dc=jayway,dc=se"));

    DummyBaseLdapNameAware otherTested = ctx.getBean(DummyBaseLdapNameAware.class);
    assertThat(otherTested.getBaseLdapPath()).isEqualTo(LdapUtils.newLdapName("dc=jayway,dc=se"));
  }

  @Test
  public void testPostProcessBeforeInitializationWithNamespaceConfigAndPooling() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorPoolingNamespaceTestContext.xml");
    DummyBaseLdapPathAware tested = ctx.getBean(DummyBaseLdapPathAware.class);

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("dc=jayway,dc=se"));

    DummyBaseLdapNameAware otherTested = ctx.getBean(DummyBaseLdapNameAware.class);
    assertThat(otherTested.getBaseLdapPath()).isEqualTo(LdapUtils.newLdapName("dc=jayway,dc=se"));
  }

}
