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

import org.jspecify.annotations.Nullable;
import infra.aot.hint.ExecutableMode;
import infra.aot.hint.MemberCategory;
import infra.aot.hint.RuntimeHints;
import infra.aot.hint.RuntimeHintsRegistrar;
import infra.aot.hint.TypeReference;

import java.util.Collections;

import infra.ldap.core.support.AbstractContextSource;
import infra.ldap.core.support.DefaultDirObjectFactory;

/**
 * A {@link RuntimeHintsRegistrar} for LDAP Core classes.
 *
 * @author Marcus Da Coregio
 */
class LdapCoreRuntimeHints implements RuntimeHintsRegistrar {

  @Override
  public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
    hints.reflection()
            .registerType(TypeReference.of("com.sun.jndi.ldap.LdapCtxFactory"),
                    (builder) -> builder.withMembers(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));
    hints.reflection()
            .registerType(AbstractContextSource.class, (builder) -> builder
                    .withMembers(MemberCategory.ACCESS_DECLARED_FIELDS));
    hints.reflection()
            .registerType(DefaultDirObjectFactory.class,
                    (builder) -> builder.withMembers(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS));

    hints.reflection()
            .registerType(TypeReference.of("javax.net.ssl.SSLSocketFactory"),
                    (builder) -> builder.withMethod("getDefault", Collections.emptyList(), ExecutableMode.INVOKE)
                            .onReachableType(TypeReference.of("com.sun.jndi.ldap.Connection")));
  }

}
