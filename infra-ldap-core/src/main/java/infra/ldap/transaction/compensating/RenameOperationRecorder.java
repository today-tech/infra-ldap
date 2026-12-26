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

package infra.ldap.transaction.compensating;

import org.jspecify.annotations.Nullable;
import infra.util.Assert;

import java.util.Objects;

import javax.naming.Name;

import infra.ldap.core.LdapOperations;
import infra.logging.Logger;
import infra.logging.LoggerFactory;
import infra.transaction.compensating.CompensatingTransactionOperationExecutor;
import infra.transaction.compensating.CompensatingTransactionOperationRecorder;

/**
 * A {@link CompensatingTransactionOperationRecorder} for keeping track of rename
 * operations. Creates {@link RenameOperationExecutor} objects for rolling back.
 *
 * @author Mattias Hellborg Arthursson
 */
public class RenameOperationRecorder implements CompensatingTransactionOperationRecorder {

  private static Logger log = LoggerFactory.getLogger(RenameOperationRecorder.class);

  private LdapOperations ldapOperations;

  /**
   * Constructor.
   *
   * @param ldapOperations The {@link LdapOperations} to supply to the created
   * {@link RebindOperationExecutor} objects.
   */
  public RenameOperationRecorder(LdapOperations ldapOperations) {
    this.ldapOperations = ldapOperations;
  }

  /*
   * @see infra.ldap.support.transaction.
   * CompensatingTransactionOperationRecorder#recordOperation(java.lang.Object[])
   */
  public CompensatingTransactionOperationExecutor recordOperation(@Nullable Object[] args) {
    log.debug("Storing rollback information for rename operation");
    Assert.notEmpty(args, "args cannot be empty");
    if (args.length != 2) {
      // This really shouldn't happen.
      throw new IllegalArgumentException("Illegal argument length");
    }
    Name oldDn = LdapTransactionUtils.getArgumentAsName(Objects.requireNonNull(args[0]));
    Name newDn = LdapTransactionUtils.getArgumentAsName(Objects.requireNonNull(args[1]));
    return new RenameOperationExecutor(this.ldapOperations, oldDn, newDn);
  }

  LdapOperations getLdapOperations() {
    return this.ldapOperations;
  }

}
