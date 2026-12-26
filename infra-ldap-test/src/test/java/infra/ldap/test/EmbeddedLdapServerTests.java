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

package infra.ldap.test;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.apache.directory.server.ldap.LdapServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import infra.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class EmbeddedLdapServerTests {

  private EmbeddedLdapServer server;

  @AfterEach
  void tearDown() throws Exception {
    if (this.server != null) {
      this.server.shutdown();
    }
  }

  @Test
  void defaultServerDoesNotListenOnNonLoopbackAddress() throws Exception {
    int port = freePort();
    this.server = EmbeddedLdapServer.newEmbeddedServer("test", "dc=jayway,dc=se", port);

    // A virtual network bridge can forward connections to loopback. Check the bound sockets directly.
    LdapServer ldap = (LdapServer) ReflectionTestUtils.getField(this.server, "ldapServer");
    InetSocketAddress loopback = new InetSocketAddress("127.0.0.1", port);
    assertThat(ldap.getTransports()).isNotEmpty().allSatisfy((transport) ->
        assertThat(transport.getAcceptor().getLocalAddresses()).containsExactly(loopback));
  }

  @Test
  void defaultServerAcceptsAdminBind() throws Exception {
    int port = freePort();
    this.server = EmbeddedLdapServer.newEmbeddedServer("test", "dc=jayway,dc=se", port);

    Hashtable<String, Object> env = new Hashtable<>();
    env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
    env.put(Context.PROVIDER_URL, "ldap://127.0.0.1:" + port + "/dc=jayway,dc=se");
    env.put(Context.SECURITY_AUTHENTICATION, "simple");
    env.put(Context.SECURITY_PRINCIPAL, "uid=admin,ou=system");
    env.put(Context.SECURITY_CREDENTIALS, "secret");
    DirContext ctx = new InitialDirContext(env);
    try {
      ctx.getAttributes("");
    }
    finally {
      ctx.close();
    }
  }

  private static int freePort() throws Exception {
    try (ServerSocket socket = new ServerSocket(0)) {
      return socket.getLocalPort();
    }
  }

}
