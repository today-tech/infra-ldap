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

package infra.ldap.test;

import infra.util.Assert;

import infra.ldap.core.ContextSource;
import infra.ldap.core.support.LdapContextSource;

/**
 * FactoryBean to create a ContextSource using the EC2 instance created by superclass.
 *
 * @deprecated with no replacement in INFRA LDAP; use
 * <a href="https://java.testcontainers.org/">Testcontainers</a> to run a real LDAP server
 * for integration tests. This class is scheduled for removal.
 */
@Deprecated(since = "1.0", forRemoval = true)
@SuppressWarnings("removal")
public class ContextSourceEc2InstanceLaunchingFactoryBean extends AbstractEc2InstanceLaunchingFactoryBean {

  private String base = "";

  private String userDn = "";

  private String password = "";

  private boolean pooled = false;

  @Override
  public final Class getObjectType() {
    return ContextSource.class;
  }

  @Override
  protected final Object doCreateInstance(final String dnsName) throws Exception {
    Assert.hasText(this.userDn, "userDn is required");
    LdapContextSource instance = new LdapContextSource();
    instance.setUrl("ldap://" + dnsName);
    instance.setUserDn(this.userDn);
    instance.setPassword(this.password);
    instance.setBase(this.base);
    instance.setPooled(this.pooled);
    setAdditionalContextSourceProperties(instance, dnsName);

    instance.afterPropertiesSet();
    return instance;
  }

  public void setPooled(boolean pooled) {
    this.pooled = pooled;
  }

  /**
   * Override to set additional properties on the ContextSource.
   *
   * @param ctx The created instance.
   * @param dnsName The dns name of the created Ec2 instance.
   */
  protected void setAdditionalContextSourceProperties(LdapContextSource ctx, final String dnsName) {
    // Nothing to do here
  }

  public void setBase(String base) {
    this.base = base;
  }

  public void setUserDn(String userDn) {
    this.userDn = userDn;
  }

  public void setPassword(String password) {
    this.password = password;
  }

}
