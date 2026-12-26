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
import infra.beans.factory.BeanCreationException;
import infra.beans.factory.NoSuchBeanDefinitionException;
import infra.context.support.ClassPathXmlApplicationContext;

import javax.naming.ldap.LdapName;

import infra.ldap.core.support.BaseLdapPathBeanPostProcessor;
import infra.ldap.support.LdapUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Integration tests for
 * {@link BaseLdapPathBeanPostProcessor}.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BaseLdapPathBeanPostprocessorITests {

  @Test
  public void testPostProcessBeforeInitialization() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorTestContext.xml");
    DummyBaseLdapPathAware tested = ctx.getBean(DummyBaseLdapPathAware.class);

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("dc=261consulting,dc=com"));

    DummyBaseLdapNameAware otherTested = ctx.getBean(DummyBaseLdapNameAware.class);
    assertThat(otherTested.getBaseLdapPath()).isEqualTo(LdapUtils.newLdapName("dc=261consulting,dc=com"));
  }

  @Test
  public void testPostProcessBeforeInitializationMultipleContextSources() throws Exception {
    try {
      new ClassPathXmlApplicationContext("/conf/baseLdapPathPostProcessorMultiContextSourceTestContext.xml");
      fail("BeanCreationException expected");
    }
    catch (BeanCreationException expected) {
      Throwable cause = expected.getCause();
      assertThat(cause instanceof NoSuchBeanDefinitionException).isTrue();
    }
  }

  @Test
  public void testPostProcessBeforeInitializationMultipleContextSourcesOneSpecified() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorMultiContextSourceOneSpecTestContext.xml");
    DummyBaseLdapPathAware tested = (DummyBaseLdapPathAware) ctx.getBean("dummyBaseContextAware");

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("cn=john doe,dc=261consulting,dc=com"));
  }

  @Test
  public void testPostProcessBeforeInitializationNoContextSource() throws Exception {
    try {
      new ClassPathXmlApplicationContext("/conf/baseLdapPathPostProcessorNoContextSourceTestContext.xml");
      fail("BeanCreationException expected");
    }
    catch (BeanCreationException expected) {
      Throwable cause = expected.getCause();
      assertThat(cause instanceof NoSuchBeanDefinitionException).isTrue();
    }
  }

  @Test
  public void testPostProcessBeforeInitializationBaseSetInProperty() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorPropertyOverrideTestContext.xml");
    DummyBaseLdapPathAware tested = (DummyBaseLdapPathAware) ctx.getBean("dummyBaseContextAware");

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("cn=john doe"));
  }

  @Test
  public void testPostProcessBeforeInitializationTransactionProxy() throws Exception {
    ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext(
            "/conf/baseLdapPathPostProcessorTransactionTestContext.xml");
    DummyBaseLdapPathAware tested = (DummyBaseLdapPathAware) ctx.getBean("dummyBaseContextAware");

    LdapName base = tested.getBaseLdapPath();
    assertThat(base).isNotNull();
    assertThat(base).isEqualTo(new LdapName("dc=261consulting,dc=com"));
  }

}
