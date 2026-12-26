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

import com.mysema.commons.lang.Assert;

import infra.transaction.CannotCreateTransactionException;
import infra.transaction.TransactionDefinition;
import infra.transaction.TransactionException;
import infra.transaction.support.DefaultTransactionStatus;
import infra.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;

import infra.logging.Logger;
import infra.logging.LoggerFactory;
import infra.transaction.compensating.CompensatingTransactionOperationManager;

/**
 * Abstract superclass for Compensating TransactionManager delegates. The actual
 * transaction work is extracted to a delegate to enable composite Transaction Managers.
 *
 * @author Mattias Hellborg Arthursson
 */
public abstract class AbstractCompensatingTransactionManagerDelegate {

  private static final Logger log = LoggerFactory.getLogger(AbstractCompensatingTransactionManagerDelegate.class);

  /**
   * Close the target resource - the implementation specific resource held in the
   * specified {@link CompensatingTransactionHolderSupport}.
   *
   * @param transactionHolderSupport the {@link CompensatingTransactionHolderSupport}
   * that holds the transaction specific target resource.
   */
  protected abstract void closeTargetResource(CompensatingTransactionHolderSupport transactionHolderSupport);

  /**
   * Get a new implementation specific {@link CompensatingTransactionHolderSupport}
   * instance.
   *
   * @return a new {@link CompensatingTransactionHolderSupport} instance.
   */
  protected abstract CompensatingTransactionHolderSupport getNewHolder();

  /**
   * Get the key (normally, a DataSource or similar) that should be used for transaction
   * synchronization.
   *
   * @return the transaction synchronization key
   */
  protected abstract Object getTransactionSynchronizationKey();

  /*
   * @seeinfra.jdbc.datasource.DataSourceTransactionManager#
   * doGetTransaction()
   */
  public Object doGetTransaction() throws TransactionException {
    CompensatingTransactionHolderSupport holder = (CompensatingTransactionHolderSupport) TransactionSynchronizationManager
            .getResource(getTransactionSynchronizationKey());
    return new CompensatingTransactionObject(holder);
  }

  /*
   * @see infra.jdbc.datasource.DataSourceTransactionManager#doBegin
   * (java.lang.Object, infra.transaction.TransactionDefinition)
   */
  public void doBegin(Object transaction, TransactionDefinition definition) throws TransactionException {
    try {
      CompensatingTransactionObject txObject = (CompensatingTransactionObject) transaction;
      if (txObject.getHolder() == null) {
        CompensatingTransactionHolderSupport contextHolder = getNewHolder();
        txObject.setHolder(contextHolder);

        TransactionSynchronizationManager.bindResource(getTransactionSynchronizationKey(), contextHolder);
      }
    }
    catch (Exception ex) {
      throw new CannotCreateTransactionException("Could not create DirContext instance for transaction", ex);
    }
  }

  /*
   * @see infra.jdbc.datasource.DataSourceTransactionManager#doCommit
   * (infra.transaction.support.DefaultTransactionStatus)
   */
  public void doCommit(DefaultTransactionStatus status) throws TransactionException {
    CompensatingTransactionObject txObject = (CompensatingTransactionObject) status.getTransaction();
    CompensatingTransactionHolderSupport holder = txObject.getHolder();
    Assert.notNull(holder, "transaction holder is null; did you already begin the transaction?");
    CompensatingTransactionOperationManager manager = Objects.requireNonNull(holder)
            .getTransactionOperationManager();
    Assert.notNull(manager, "transaction manager is null; has the transaction already been closed?");
    Objects.requireNonNull(manager).commit();

  }

  /*
   * @see infra.jdbc.datasource.DataSourceTransactionManager#doRollback
   * (infra.transaction.support.DefaultTransactionStatus)
   */
  public void doRollback(DefaultTransactionStatus status) throws TransactionException {
    CompensatingTransactionObject txObject = (CompensatingTransactionObject) status.getTransaction();
    CompensatingTransactionHolderSupport holder = txObject.getHolder();
    Assert.notNull(holder, "transaction holder is null; did you already begin the transaction?");
    CompensatingTransactionOperationManager manager = Objects.requireNonNull(holder)
            .getTransactionOperationManager();
    Assert.notNull(manager, "transaction manager is null; has the transaction already been closed?");
    Objects.requireNonNull(manager).rollback();
  }

  /*
   * @seeinfra.jdbc.datasource.DataSourceTransactionManager#
   * doCleanupAfterCompletion(java.lang.Object)
   */
  public void doCleanupAfterCompletion(Object transaction) {
    log.debug("Cleaning stored transaction synchronization");
    TransactionSynchronizationManager.unbindResource(getTransactionSynchronizationKey());

    CompensatingTransactionObject txObject = (CompensatingTransactionObject) transaction;
    CompensatingTransactionHolderSupport transactionHolderSupport = txObject.getHolder();
    Assert.notNull(transactionHolderSupport, "transaction holder is null; did you already begin the transaction?");

    closeTargetResource(Objects.requireNonNull(transactionHolderSupport));

    transactionHolderSupport.clear();
  }

}
