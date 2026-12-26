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

package infra.ldap.pool2.factory;

import org.jspecify.annotations.Nullable;
import infra.dao.DataAccessResourceFailureException;

import javax.naming.directory.DirContext;
import javax.naming.ldap.LdapContext;

import infra.ldap.core.ContextSource;
import infra.ldap.pool2.DelegatingDirContext;
import infra.ldap.pool2.DirContextType;
import infra.ldap.pool2.MutableDelegatingLdapContext;

/**
 * A {@link PooledContextSource} subclass that creates
 * {@link MutableDelegatingLdapContext} instances. This enables the INFRA LDAP pooling to
 * be used in scenarios that require request controls to be set, such as paged results.
 * <p>
 * Request controls set through the returned context are written through to the pooled
 * connection, so they are per-borrower state: they are cleared when the context is closed
 * and returned to the pool, and must be set again by the next borrower.
 *
 * @author Anindya Chatterjee
 */
public class MutablePooledContextSource extends PooledContextSource {

  /**
   * Creates a new pooling context source, setting up the DirContext object factory and
   * generic keyed object pool.
   *
   * @param poolConfig pool configurations to set.
   * @deprecated Please supply the underlying {@link ContextSource} in the constructor
   */
  @Deprecated
  public MutablePooledContextSource(@Nullable PoolConfig poolConfig) {
    super(poolConfig);
  }

  /**
   * Creates a new pooling context source, setting up the DirContext object factory and
   * generic keyed object pool.
   *
   * @param contextSource the underlying {@link ContextSource}
   * @param poolConfig pool configurations to set.
   */
  public MutablePooledContextSource(ContextSource contextSource, @Nullable PoolConfig poolConfig) {
    super(contextSource, poolConfig);
  }

  protected DirContext getContext(DirContextType dirContextType) {
    final DirContext dirContext;
    try {
      dirContext = (DirContext) this.keyedObjectPool.borrowObject(dirContextType);
    }
    catch (Exception ex) {
      throw new DataAccessResourceFailureException("Failed to borrow DirContext from pool.", ex);
    }

    if (dirContext instanceof LdapContext) {
      return new MutableDelegatingLdapContext(this.keyedObjectPool, (LdapContext) dirContext, dirContextType);
    }

    return new DelegatingDirContext(this.keyedObjectPool, dirContext, dirContextType);
  }

}
