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

package infra.ldap.itest.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import infra.beans.factory.annotation.Autowired;
import infra.ldap.core.DistinguishedNameEditor;

import infra.test.context.ContextConfiguration;
import infra.test.context.junit.jupiter.InfraExtension;

import javax.naming.ldap.LdapName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link DistinguishedNameEditor}.
 *
 * @author Mattias Hellborg Arthursson
 */
@ExtendWith(InfraExtension.class)
@ContextConfiguration(locations = { "/conf/distinguishedNameEditorTestContext.xml" })
public class DistinguishedNameEditorITests {

	@Autowired
	private DummyDistinguishedNameConsumer distinguishedNameConsumer;

	@Test
	public void testDistinguishedNameEditor() throws Exception {
		assertThat(this.distinguishedNameConsumer).isNotNull();
    LdapName name = this.distinguishedNameConsumer.getDistinguishedName();
		assertThat(name).isEqualTo(new LdapName("dc=jayway, dc=se"));
	}

}
