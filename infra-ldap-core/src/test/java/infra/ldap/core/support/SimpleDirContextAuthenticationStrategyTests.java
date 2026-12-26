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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Hashtable;

import javax.naming.Context;

import infra.ldap.AuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class SimpleDirContextAuthenticationStrategyTests {

  private SimpleDirContextAuthenticationStrategy tested;

  @BeforeEach
  public void setUp() throws Exception {
    this.tested = new SimpleDirContextAuthenticationStrategy();
  }

  @Test
  public void testSetupEnvironment() {
    Hashtable env = new Hashtable();
    this.tested.setupEnvironment(env, "cn=John Doe", "pw");

    assertThat(env.get(Context.SECURITY_AUTHENTICATION)).isEqualTo("simple");
    assertThat(env.get(Context.SECURITY_PRINCIPAL)).isEqualTo("cn=John Doe");
    assertThat(env.get(Context.SECURITY_CREDENTIALS)).isEqualTo("pw");
  }

  @Test
  public void testProcessContextAfterCreation() {
    Hashtable env = new Hashtable();
    this.tested.processContextAfterCreation(null, "cn=John Doe", "pw");

    assertThat(env.isEmpty()).isTrue();
  }

  @Test
  public void setupEnvironmentWhenUserDnIsSetAndPasswordIsEmptyThenAuthenticationException() {
    Hashtable<String, Object> env = new Hashtable<>();
    assertThatExceptionOfType(AuthenticationException.class)
      .isThrownBy(() -> this.tested.setupEnvironment(env, "cn=John Doe", ""));
  }

  @Test
  public void setupEnvironmentWhenUserDnIsSetAndPasswordIsNullThenAuthenticationException() {
    Hashtable<String, Object> env = new Hashtable<>();
    assertThatExceptionOfType(AuthenticationException.class)
      .isThrownBy(() -> this.tested.setupEnvironment(env, "cn=John Doe", null));
  }

  @Test
  public void setupEnvironmentWhenUserDnAndPasswordAreEmptyThenSucceeds() {
    Hashtable<String, Object> env = new Hashtable<>();
    this.tested.setupEnvironment(env, "", "");
    assertThat(env.get(Context.SECURITY_AUTHENTICATION)).isEqualTo("simple");
    assertThat(env.get(Context.SECURITY_PRINCIPAL)).isEqualTo("");
    assertThat(env.get(Context.SECURITY_CREDENTIALS)).isEqualTo("");
  }

}
