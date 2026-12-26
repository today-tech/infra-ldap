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

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

import infra.ldap.core.AuthenticatedLdapEntryContextCallback;
import infra.ldap.core.AuthenticatedLdapEntryContextMapper;
import infra.ldap.core.DirContextOperations;
import infra.ldap.core.LdapEntryIdentification;
import infra.ldap.support.LdapUtils;

/**
 * Attempts to perform an LDAP operation in the authenticated context, because Active
 * Directory might allow bind with incorrect password (specifically empty password), and
 * later refuse operations. We want to fail fast when authenticating.
 * {@link #mapWithContext(javax.naming.directory.DirContext, LdapEntryIdentification)}
 * returns the {@link DirContextOperations} instance that results from the lookup
 * operation. This instance can be used to obtain information regarding the authenticated
 * user.
 *
 * @author Hugo Josefson
 * @author Mattias Hellborg Arthursson
 */
public class LookupAttemptingCallback
        implements AuthenticatedLdapEntryContextCallback, AuthenticatedLdapEntryContextMapper<DirContextOperations> {

  @Override
  public void executeWithContext(DirContext ctx, LdapEntryIdentification ldapEntryIdentification) {
    mapWithContext(ctx, ldapEntryIdentification);
  }

  @Override
  public DirContextOperations mapWithContext(DirContext ctx, LdapEntryIdentification ldapEntryIdentification) {
    try {
      return (DirContextOperations) ctx.lookup(ldapEntryIdentification.getRelativeName());
    }
    catch (NamingException ex) {
      // rethrow, because we aren't allowed to throw checked exceptions.
      throw LdapUtils.convertLdapException(ex);
    }
  }

}
