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

import infra.core.conversion.ConverterRegistry;

/**
 * A utility class for working with INFRA LDAP converters.
 *
 * @author Josh Cummings
 */
public final class ConverterUtils {

  /**
   * Register INFRA LDAP's default converters to the given {@link ConverterRegistry}.
   *
   * @param registry the {@link ConverterRegistry} to configure
   */
  public static void addDefaultConverters(ConverterRegistry registry) {
    registry.addConverter(new StringToNameConverter());
    registry.addConverter(new NameToStringConverter());
  }

  private ConverterUtils() {

  }

}
