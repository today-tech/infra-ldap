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

package infra.ldap.aot.hint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import infra.aot.hint.MemberCategory;
import infra.aot.hint.RuntimeHints;
import infra.aot.hint.RuntimeHintsRegistrar;
import infra.aot.hint.TypeReference;
import infra.aot.hint.predicate.RuntimeHintsPredicates;
import infra.util.ClassUtils;
import infra.util.InfraStrategies;

import javax.net.ssl.SSLSocketFactory;

import infra.ldap.core.support.AbstractContextSource;
import infra.ldap.core.support.DefaultDirObjectFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link LdapCoreRuntimeHints}
 */
public class LdapCoreRuntimeHintsTests {

  private final RuntimeHints hints = new RuntimeHints();

  @BeforeEach
  public void setup() {
    InfraStrategies.forResourceLocation("META-INF/config/aot.factories")
            .load(RuntimeHintsRegistrar.class)
            .forEach((registrar) -> registrar.registerHints(this.hints, ClassUtils.getDefaultClassLoader()));
  }

  @Test
  public void ldapCtxFactoryHasHints() {
    assertThat(RuntimeHintsPredicates.reflection()
            .onType(TypeReference.of("com.sun.jndi.ldap.LdapCtxFactory"))
            .withMemberCategories(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS)).accepts(this.hints);
  }

  @Test
  public void abstractContextSourceHasHints() {
    assertThat(RuntimeHintsPredicates.reflection()
            .onType(AbstractContextSource.class)
            .withMemberCategories(MemberCategory.ACCESS_DECLARED_FIELDS))
            .accepts(this.hints);
  }

  @Test
  public void defaultDirObjectFactoryHasHints() {
    assertThat(RuntimeHintsPredicates.reflection()
            .onType(DefaultDirObjectFactory.class)
            .withMemberCategories(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS)).accepts(this.hints);
  }

  @Test
  public void sslSocketFactoryHasHints() throws Exception {
    assertThat(RuntimeHintsPredicates.reflection().onMethodInvocation(SSLSocketFactory.class.getDeclaredMethod("getDefault")))
            .accepts(this.hints);
  }

}
