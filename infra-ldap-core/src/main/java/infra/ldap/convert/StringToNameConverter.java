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

package infra.ldap.convert;

import javax.naming.Name;

import infra.core.conversion.Converter;
import infra.ldap.odm.core.ObjectDirectoryMapper;
import infra.ldap.support.LdapUtils;

/**
 * A converter from {@link String} to {@link Name}.
 *
 * <p>
 * Helpful for {@link ObjectDirectoryMapper} for
 * converting fields. Also helpful when binding {@link Name} instances in web applications
 * applications.
 *
 * @author Josh Cummings
 */
public final class StringToNameConverter implements Converter<String, Name> {

  @Override
  public Name convert(String source) {
    return LdapUtils.newLdapName(source);
  }

}
