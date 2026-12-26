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

package infra.transaction.compensating.support;

import infra.transaction.TransactionSystemException;

import java.util.Stack;

import infra.logging.Logger;
import infra.logging.LoggerFactory;
import infra.transaction.compensating.CompensatingTransactionOperationExecutor;
import infra.transaction.compensating.CompensatingTransactionOperationFactory;
import infra.transaction.compensating.CompensatingTransactionOperationManager;
import infra.transaction.compensating.CompensatingTransactionOperationRecorder;

/**
 * Default implementation of {@link CompensatingTransactionOperationManager}. Manages a
 * stack of {@link CompensatingTransactionOperationExecutor} objects and performs rollback
 * of these in the reverse order.
 *
 * @author Mattias Hellborg Arthursson
 */
public class DefaultCompensatingTransactionOperationManager implements CompensatingTransactionOperationManager {

  private static Logger log = LoggerFactory.getLogger(DefaultCompensatingTransactionOperationManager.class);

  private Stack<CompensatingTransactionOperationExecutor> operationExecutors = new Stack<>();

  private CompensatingTransactionOperationFactory operationFactory;

  /**
   * Set the {@link CompensatingTransactionOperationFactory} to use.
   *
   * @param operationFactory the {@link CompensatingTransactionOperationFactory}.
   */
  public DefaultCompensatingTransactionOperationManager(CompensatingTransactionOperationFactory operationFactory) {
    this.operationFactory = operationFactory;
  }

  /*
   * @see infra.transaction.compensating.
   * CompensatingTransactionOperationManager#performOperation(java.lang.Object,
   * java.lang.String, java.lang.Object[])
   */
  public void performOperation(Object resource, String operation, Object[] args) {
    CompensatingTransactionOperationRecorder recorder = this.operationFactory.createRecordingOperation(resource,
            operation);
    CompensatingTransactionOperationExecutor executor = recorder.recordOperation(args);

    executor.performOperation();

    // Don't push the executor until the actual operation passed.
    this.operationExecutors.push(executor);
  }

  /*
   * @see infra.ldap.support.transaction.
   * CompensatingTransactionOperationManager#rollback()
   */
  public void rollback() {
    log.debug("Performing rollback");
    while (!this.operationExecutors.isEmpty()) {
      CompensatingTransactionOperationExecutor rollbackOperation = this.operationExecutors.pop();
      try {
        rollbackOperation.rollback();
      }
      catch (Exception ex) {
        throw new TransactionSystemException("Error occurred during rollback", ex);
      }
    }
  }

  /**
   * Get the rollback operations. Used for testing purposes.
   *
   * @return the rollback operations.
   */
  protected Stack<CompensatingTransactionOperationExecutor> getOperationExecutors() {
    return this.operationExecutors;
  }

  /**
   * Set the rollback operations. Package protected - for testing purposes only.
   *
   * @param operationExecutors the rollback operations.
   */
  void setOperationExecutors(Stack<CompensatingTransactionOperationExecutor> operationExecutors) {
    this.operationExecutors = operationExecutors;
  }

  /*
   * @see infra.ldap.support.transaction.
   * CompensatingTransactionOperationManager#commit()
   */
  public void commit() {
    log.debug("Performing commit");
    for (CompensatingTransactionOperationExecutor operationExecutor : this.operationExecutors) {
      try {
        operationExecutor.commit();
      }
      catch (Exception ex) {
        throw new TransactionSystemException("Error occurred during commit", ex);
      }
    }
  }

}
