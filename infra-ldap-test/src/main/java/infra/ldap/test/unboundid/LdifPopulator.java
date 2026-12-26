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

package infra.ldap.test.unboundid;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.jspecify.annotations.Nullable;
import infra.beans.factory.InitializingBean;
import infra.core.io.ByteArrayResource;
import infra.core.io.Resource;
import infra.util.Assert;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import infra.ldap.core.ContextSource;
import infra.ldap.support.LdapUtils;

/**
 * Populates an LDAP directory from an LDIF resource on startup.
 *
 * @author Mattias Hellborg Arthursson
 */
public class LdifPopulator implements InitializingBean {

  private @Nullable Resource resource;

  private @Nullable ContextSource contextSource;

  private String base = "";

  private boolean clean = false;

  private String defaultBase = "";

  public void setContextSource(ContextSource contextSource) {
    this.contextSource = contextSource;
  }

  public void setResource(Resource resource) {
    this.resource = resource;
  }

  public void setBase(String base) {
    this.base = base;
  }

  public void setClean(boolean clean) {
    this.clean = clean;
  }

  public void setDefaultBase(String defaultBase) {
    this.defaultBase = defaultBase;
  }

  @Override
  public void afterPropertiesSet() throws Exception {
    Assert.notNull(this.contextSource, "ContextSource must be specified");
    Assert.notNull(this.resource, "Resource must be specified");

    if (!LdapUtils.newLdapName(this.base).equals(LdapUtils.newLdapName(this.defaultBase))) {
      List<String> lines = IOUtils.readLines(this.resource.getInputStream());

      StringWriter sw = new StringWriter();
      PrintWriter writer = new PrintWriter(sw);
      for (String line : lines) {
        writer.println(StringUtils.replace(line, this.defaultBase, this.base));
      }

      writer.flush();
      this.resource = new ByteArrayResource(sw.toString().getBytes("UTF8"));
    }

    if (this.clean) {
      LdapTestUtils.clearSubContexts(this.contextSource, LdapUtils.emptyLdapName());
    }

    LdapTestUtils.loadLdif(this.contextSource, this.resource);
  }

}
