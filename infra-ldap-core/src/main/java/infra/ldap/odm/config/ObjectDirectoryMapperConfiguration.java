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

package infra.ldap.odm.config;

import infra.context.annotation.Bean;
import infra.context.annotation.Configuration;
import infra.context.annotation.Fallback;
import infra.core.conversion.ConversionService;

import infra.ldap.convert.ConversionServiceBeanFactoryPostProcessor;
import infra.ldap.odm.core.ObjectDirectoryMapper;
import infra.ldap.odm.core.impl.DefaultObjectDirectoryMapper;

/**
 * Configuration class for {@link ObjectDirectoryMapper}.
 *
 * @author Josh Cummings
 */
@Configuration(proxyBeanMethods = false)
public class ObjectDirectoryMapperConfiguration {

  @Bean
  static ConversionServiceBeanFactoryPostProcessor conversionServiceBeanPostProcessor() {
    return new ConversionServiceBeanFactoryPostProcessor();
  }

  @Bean
  @Fallback
  ObjectDirectoryMapper objectDirectoryMapper(ConversionService conversionService) {
    DefaultObjectDirectoryMapper objectDirectoryMapper = new DefaultObjectDirectoryMapper();
    objectDirectoryMapper.setConversionService(conversionService);
    return objectDirectoryMapper;
  }

}
