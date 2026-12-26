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

package infra.ldap.core.support;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

import javax.naming.ldap.LdapName;

import infra.beans.factory.InitializationBeanPostProcessor;
import infra.beans.factory.NoSuchBeanDefinitionException;
import infra.context.ApplicationContext;
import infra.context.ApplicationContextAware;
import infra.core.Ordered;
import infra.ldap.support.LdapUtils;
import infra.util.Assert;
import infra.util.StringUtils;

/**
 * This <code>BeanPostProcessor</code> checks each bean if it implements
 * {@link BaseLdapNameAware}. If it does, the default context
 * base LDAP path will be determined, and that value will be injected to the
 * {@link BaseLdapNameAware#setBaseLdapPath(javax.naming.ldap.LdapName)} method of the processed
 * bean.
 * <p>
 * If the <code>baseLdapPath</code> property of this <code>BeanPostProcessor</code> is
 * set, that value will be used. Otherwise, in order to determine which base LDAP path to
 * supply to the instance the <code>ApplicationContext</code> is searched for any beans
 * that are implementations of {@link BaseLdapPathSource}. If one single occurrence is
 * found, that instance is queried for its base path, and that is what will be injected.
 * If more than one {@link BaseLdapPathSource} instance is configured in the
 * <code>ApplicationContext</code>, the name of the one to use will need to be specified
 * to the <code>baseLdapPathSourceName</code> property; otherwise the post processing will
 * fail. If no {@link BaseLdapPathSource} implementing bean is found in the context and
 * the <code>basePath</code> property is not set, post processing will also fail.
 *
 * @author Mattias Hellborg Arthursson
 */
public class BaseLdapPathBeanPostProcessor implements InitializationBeanPostProcessor, ApplicationContextAware, Ordered {

  private @Nullable ApplicationContext applicationContext;

  private @Nullable LdapName basePath;

  private @Nullable String baseLdapPathSourceName;

  private int order = Ordered.LOWEST_PRECEDENCE;

  @Override
  public Object postProcessBeforeInitialization(Object bean, String beanName) {
    if (bean instanceof BaseLdapNameAware baseLdapNameAware) {

      if (this.basePath != null) {
        baseLdapNameAware.setBaseLdapPath(LdapUtils.newLdapName(this.basePath));
      }
      else {
        BaseLdapPathSource ldapPathSource = getBaseLdapPathSourceFromApplicationContext();
        baseLdapNameAware.setBaseLdapPath(LdapUtils.newLdapName(ldapPathSource.getBaseLdapName()));
      }
    }
    return bean;
  }

  BaseLdapPathSource getBaseLdapPathSourceFromApplicationContext() {
    Assert.notNull(this.applicationContext, "applicationContext is required");
    if (StringUtils.isNotEmpty(this.baseLdapPathSourceName)) {
      return this.applicationContext.getBean(this.baseLdapPathSourceName, BaseLdapPathSource.class);
    }

    Collection<BaseLdapPathSource> beans = this.applicationContext.getBeansOfType(BaseLdapPathSource.class)
            .values();
    if (beans.isEmpty()) {
      throw new NoSuchBeanDefinitionException("No BaseLdapPathSource implementation definition found");
    }
    else if (beans.size() == 1) {
      return beans.iterator().next();
    }
    else {
      BaseLdapPathSource found = null;

      // Try to find the correct one
      for (BaseLdapPathSource bean : beans) {
        if (bean instanceof AbstractContextSource) {
          if (found != null) {
            // More than one found - nothing much to do.
            throw new NoSuchBeanDefinitionException(
                    "More than BaseLdapPathSource implementation definition found in current ApplicationContext; "
                            + "unable to determine the one to use. Please specify 'baseLdapPathSourceName'");
          }

          found = bean;
        }
      }

      if (found == null) {
        throw new NoSuchBeanDefinitionException(
                "More than BaseLdapPathSource implementation definition found in current ApplicationContext; "
                        + "unable to determine the one to use (one of them should be an AbstractContextSource instance). "
                        + "Please specify 'baseLdapPathSourceName'");
      }

      return found;
    }
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) {
    // Do nothing for this implementation
    return bean;
  }

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) {
    this.applicationContext = applicationContext;
  }

  public void setBasePath(String basePath) {
    this.basePath = LdapUtils.newLdapName(basePath);
  }

  /**
   * Set the name of the <code>ContextSource</code> bean to use for getting the base
   * path. This method is typically useful if several ContextSource instances have been
   * configured.
   *
   * @param contextSourceName the name of the <code>ContextSource</code> bean to use for
   * determining the base path.
   */
  public void setBaseLdapPathSourceName(String contextSourceName) {
    this.baseLdapPathSourceName = contextSourceName;
  }

  /**
   * Set the order value of this object for sorting purposes.
   *
   * @param order the order of this instance. Defaults to
   * <code>Ordered.LOWEST_PRECEDENCE</code>.
   * @see Ordered
   */
  public void setOrder(int order) {
    this.order = order;
  }

  public int getOrder() {
    return this.order;
  }

}
